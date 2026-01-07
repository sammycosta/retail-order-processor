export interface Product {
  id: number;
  name: string;
  price: number;
  stockQuantity: number;
}

export interface OrderRequest {
  customerName: string;
  productId: number;
  quantity: number;
}

export interface OrderResponse {
  id: number;
  customerName: string;
  productName: string;
  quantity: number;
  totalAmount: number;
  status: 'PENDING' | 'PROCESSED' | 'ERROR'; 
}