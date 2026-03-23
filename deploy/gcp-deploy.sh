#!/usr/bin/env bash
# =============================================================
# GCP Deployment Script for Enterprise Inventory Management SaaS
# =============================================================
#
# This script automates deployment to Google Cloud GKE.
#
# Prerequisites:
#   - Google Cloud SDK (gcloud) installed and authenticated
#   - kubectl installed
#   - Helm 3 installed
#   - Docker installed
#
# Usage:
#   chmod +x deploy/gcp-deploy.sh
#   ./deploy/gcp-deploy.sh
#
# Environment Variables (override defaults):
#   GCP_PROJECT_ID  - GCP project ID
#   GCP_REGION      - GCP region (default: us-central1)
#   GCP_ZONE        - GCP zone (default: us-central1-a)
#   CLUSTER_NAME    - GKE cluster name (default: enterprise-saas-cluster)
#   RELEASE_NAME    - Helm release name (default: enterprise-saas)
#   IMAGE_TAG       - Docker image tag (default: latest)
# =============================================================

set -euo pipefail

# -----------------------------------------------------------
# Configuration
# -----------------------------------------------------------
GCP_PROJECT_ID="${GCP_PROJECT_ID:?Error: GCP_PROJECT_ID environment variable is required}"
GCP_REGION="${GCP_REGION:-us-central1}"
GCP_ZONE="${GCP_ZONE:-us-central1-a}"
CLUSTER_NAME="${CLUSTER_NAME:-enterprise-saas-cluster}"
RELEASE_NAME="${RELEASE_NAME:-enterprise-saas}"
NAMESPACE="enterprise-saas"
IMAGE_TAG="${IMAGE_TAG:-latest}"

# Container Registry base URL
GCR_HOSTNAME="gcr.io"
GCR_BASE="${GCR_HOSTNAME}/${GCP_PROJECT_ID}"

# Image names
BACKEND_IMAGE="${GCR_BASE}/enterprise-saas-backend"
FRONTEND_IMAGE="${GCR_BASE}/enterprise-saas-frontend"

# Script directory (for relative paths)
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

# -----------------------------------------------------------
# Helper Functions
# -----------------------------------------------------------
log() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] $*"
}

error() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] ERROR: $*" >&2
    exit 1
}

# -----------------------------------------------------------
# Step 1: Verify prerequisites
# -----------------------------------------------------------
log "Verifying prerequisites..."

command -v gcloud >/dev/null 2>&1 || error "gcloud CLI is not installed"
command -v kubectl >/dev/null 2>&1 || error "kubectl is not installed"
command -v helm >/dev/null 2>&1 || error "helm is not installed"
command -v docker >/dev/null 2>&1 || error "docker is not installed"

log "All prerequisites are installed."

# -----------------------------------------------------------
# Step 2: Configure gcloud project
# -----------------------------------------------------------
log "Setting GCP project to: ${GCP_PROJECT_ID}"
gcloud config set project "${GCP_PROJECT_ID}"

# Enable required APIs (idempotent)
log "Enabling required GCP APIs..."
gcloud services enable container.googleapis.com \
    containerregistry.googleapis.com \
    cloudbuild.googleapis.com \
    --quiet

# -----------------------------------------------------------
# Step 3: Create GKE cluster (if it does not exist)
# -----------------------------------------------------------
log "Checking if GKE cluster '${CLUSTER_NAME}' exists..."

if gcloud container clusters describe "${CLUSTER_NAME}" \
    --zone "${GCP_ZONE}" \
    --project "${GCP_PROJECT_ID}" >/dev/null 2>&1; then
    log "Cluster '${CLUSTER_NAME}' already exists. Skipping creation."
else
    log "Creating GKE cluster '${CLUSTER_NAME}'..."
    gcloud container clusters create "${CLUSTER_NAME}" \
        --zone "${GCP_ZONE}" \
        --num-nodes 3 \
        --machine-type e2-standard-4 \
        --disk-size 50GB \
        --enable-autoscaling \
        --min-nodes 2 \
        --max-nodes 6 \
        --enable-autorepair \
        --enable-autoupgrade \
        --release-channel regular \
        --quiet
    log "Cluster '${CLUSTER_NAME}' created successfully."
fi

# -----------------------------------------------------------
# Step 4: Get cluster credentials for kubectl
# -----------------------------------------------------------
log "Fetching cluster credentials..."
gcloud container clusters get-credentials "${CLUSTER_NAME}" \
    --zone "${GCP_ZONE}" \
    --project "${GCP_PROJECT_ID}"

# -----------------------------------------------------------
# Step 5: Configure Docker for GCR authentication
# -----------------------------------------------------------
log "Configuring Docker authentication for GCR..."
gcloud auth configure-docker --quiet

# -----------------------------------------------------------
# Step 6: Build and push Docker images
# -----------------------------------------------------------
log "Building backend Docker image..."
docker build \
    -t "${BACKEND_IMAGE}:${IMAGE_TAG}" \
    -f "${PROJECT_ROOT}/backend/Dockerfile" \
    "${PROJECT_ROOT}/backend"

log "Pushing backend image to GCR..."
docker push "${BACKEND_IMAGE}:${IMAGE_TAG}"

log "Building frontend Docker image..."
docker build \
    -t "${FRONTEND_IMAGE}:${IMAGE_TAG}" \
    -f "${PROJECT_ROOT}/frontend/Dockerfile" \
    "${PROJECT_ROOT}/frontend"

log "Pushing frontend image to GCR..."
docker push "${FRONTEND_IMAGE}:${IMAGE_TAG}"

log "Images pushed successfully."

# -----------------------------------------------------------
# Step 7: Create namespace (if it does not exist)
# -----------------------------------------------------------
log "Ensuring namespace '${NAMESPACE}' exists..."
kubectl create namespace "${NAMESPACE}" --dry-run=client -o yaml | kubectl apply -f -

# -----------------------------------------------------------
# Step 8: Deploy Kafka infrastructure
# -----------------------------------------------------------
log "Deploying Kafka infrastructure..."

# Wait for Zookeeper to be ready before proceeding
log "Waiting for Zookeeper to be ready..."
kubectl apply -f "${PROJECT_ROOT}/k8s/kafka-deployment.yaml" --namespace "${NAMESPACE}" 2>/dev/null || true

# The Helm chart handles Kafka deployment; the raw manifest above is
# applied as a fallback / standalone option. Helm values take precedence.

# -----------------------------------------------------------
# Step 9: Install or upgrade Helm chart
# -----------------------------------------------------------
log "Deploying application with Helm..."
helm upgrade --install "${RELEASE_NAME}" \
    "${PROJECT_ROOT}/k8s/helm/enterprise-saas" \
    --namespace "${NAMESPACE}" \
    --set global.namespace="${NAMESPACE}" \
    --set global.imageRegistry="${GCR_BASE}" \
    --set backend.image.repository="enterprise-saas-backend" \
    --set backend.image.tag="${IMAGE_TAG}" \
    --set frontend.image.repository="enterprise-saas-frontend" \
    --set frontend.image.tag="${IMAGE_TAG}" \
    --set kafka.enabled=true \
    --wait \
    --timeout 10m

log "Helm deployment completed."

# -----------------------------------------------------------
# Step 10: Wait for Kafka readiness
# -----------------------------------------------------------
log "Waiting for Kafka pods to be ready..."
kubectl rollout status statefulset/"${RELEASE_NAME}-kafka" \
    -n "${NAMESPACE}" \
    --timeout=300s 2>/dev/null || log "Warning: Kafka rollout status check timed out. Check manually."

log "Waiting for Zookeeper pods to be ready..."
kubectl rollout status deployment/"${RELEASE_NAME}-zookeeper" \
    -n "${NAMESPACE}" \
    --timeout=180s 2>/dev/null || log "Warning: Zookeeper rollout status check timed out. Check manually."

# -----------------------------------------------------------
# Step 11: Verify deployment
# -----------------------------------------------------------
log "Verifying deployment..."
kubectl get pods -n "${NAMESPACE}"
kubectl get services -n "${NAMESPACE}"
kubectl get statefulsets -n "${NAMESPACE}"
kubectl get ingress -n "${NAMESPACE}" 2>/dev/null || true

# -----------------------------------------------------------
# Step 12: Print access information
# -----------------------------------------------------------
echo ""
echo "========================================================"
echo "  Deployment Complete!"
echo "========================================================"
echo ""
echo "  Project:   ${GCP_PROJECT_ID}"
echo "  Cluster:   ${CLUSTER_NAME}"
echo "  Namespace: ${NAMESPACE}"
echo "  Release:   ${RELEASE_NAME}"
echo ""

# Try to get the ingress IP
INGRESS_IP=$(kubectl get ingress -n "${NAMESPACE}" -o jsonpath='{.items[0].status.loadBalancer.ingress[0].ip}' 2>/dev/null || echo "")

if [ -n "${INGRESS_IP}" ]; then
    echo "  Access URL: https://${INGRESS_IP}"
    echo ""
    echo "  Configure DNS to point your domain to: ${INGRESS_IP}"
else
    echo "  Ingress IP not yet assigned. Check with:"
    echo "    kubectl get ingress -n ${NAMESPACE}"
    echo ""
    echo "  Or use port-forwarding:"
    echo "    kubectl port-forward svc/${RELEASE_NAME}-frontend 8080:80 -n ${NAMESPACE}"
    echo "    Then visit: http://localhost:8080"
fi

echo ""
echo "========================================================"
