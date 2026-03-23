export interface Category {
  id: number;
  name: string;
  description: string;
  productCount?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface CategoryDTO {
  name: string;
  description: string;
}
