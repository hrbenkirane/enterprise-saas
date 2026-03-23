export interface DashboardReport {
  totalProducts: number;
  totalCategories: number;
  totalSuppliers: number;
  totalValue: number;
  lowStockProducts: LowStockProduct[];
  recentProducts: RecentProduct[];
}

export interface LowStockProduct {
  id: number;
  name: string;
  sku: string;
  quantity: number;
}

export interface RecentProduct {
  id: number;
  name: string;
  sku: string;
  price: number;
  quantity: number;
  createdAt: string;
}
