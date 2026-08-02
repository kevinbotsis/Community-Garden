export interface ReceiptItem {
  name: string;
  cost: number;
  quantity: number;
  subtotal: number;
}

export interface Receipt {
  items: ReceiptItem[];
  total: number;
  timestamp: Date;
  username: string;
}
