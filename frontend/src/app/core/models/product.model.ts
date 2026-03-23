export interface Product {
  id: number;
  name: string;
  description: string;
  sku: string;
  price: number;
  quantity: number;
  categoryId: number;
  categoryName?: string;
  supplierId: number;
  supplierName?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ProductDTO {
  name: string;
  description: string;
  sku: string;
  price: number;
  quantity: number;
  categoryId: number;
  supplierId: number;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  currentPage: number;
}
