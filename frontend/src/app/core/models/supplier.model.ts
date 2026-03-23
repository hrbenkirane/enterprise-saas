export interface Supplier {
  id: number;
  name: string;
  contactEmail: string;
  contactPhone: string;
  address: string;
  productCount?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface SupplierDTO {
  name: string;
  contactEmail: string;
  contactPhone: string;
  address: string;
}
