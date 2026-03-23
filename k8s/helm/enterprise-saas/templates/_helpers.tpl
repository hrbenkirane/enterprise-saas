{{/*
Expand the name of the chart.
*/}}
{{- define "enterprise-saas.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Create a default fully qualified app name.
*/}}
{{- define "enterprise-saas.fullname" -}}
{{- if .Values.fullnameOverride }}
{{- .Values.fullnameOverride | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- $name := default .Chart.Name .Values.nameOverride }}
{{- if contains $name .Release.Name }}
{{- .Release.Name | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- printf "%s-%s" .Release.Name $name | trunc 63 | trimSuffix "-" }}
{{- end }}
{{- end }}
{{- end }}

{{/*
Create chart name and version as used by the chart label.
*/}}
{{- define "enterprise-saas.chart" -}}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Common labels
*/}}
{{- define "enterprise-saas.labels" -}}
helm.sh/chart: {{ include "enterprise-saas.chart" . }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
app.kubernetes.io/part-of: enterprise-saas
{{- end }}

{{/*
Backend selector labels
*/}}
{{- define "enterprise-saas.backend.selectorLabels" -}}
app.kubernetes.io/name: {{ include "enterprise-saas.fullname" . }}-backend
app.kubernetes.io/component: api
{{- end }}

{{/*
Frontend selector labels
*/}}
{{- define "enterprise-saas.frontend.selectorLabels" -}}
app.kubernetes.io/name: {{ include "enterprise-saas.fullname" . }}-frontend
app.kubernetes.io/component: ui
{{- end }}

{{/*
Postgres selector labels
*/}}
{{- define "enterprise-saas.postgres.selectorLabels" -}}
app.kubernetes.io/name: {{ include "enterprise-saas.fullname" . }}-postgres
app.kubernetes.io/component: database
{{- end }}

{{/*
Image name helper
*/}}
{{- define "enterprise-saas.image" -}}
{{- if .global.imageRegistry }}
{{- printf "%s/%s:%s" .global.imageRegistry .image.repository .image.tag }}
{{- else }}
{{- printf "%s:%s" .image.repository .image.tag }}
{{- end }}
{{- end }}
