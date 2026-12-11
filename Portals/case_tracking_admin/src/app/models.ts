export interface CustomerAccount {
  accountNumber: string;
  channel: string;
}

export interface CustomerQualification {
  qualId: string;
  accountNumber: string;
  channel: string;
  vin: string;
  qualCode: string;
  qualName: string;
  qualStatus: string;
  programCode: string;
  effectiveOn: string;
  expiresOn: string;
}

export interface QualificationsResponse {
  channel: string;
  accountNumber: string;
  count: number;
  qualifications: CustomerQualification[];
}

export interface CustomerOrder {
  orderId: string;
  orderNumber: string;
  accountNumber: string;
  channel: string;
  vin: string;
  orderType: string;
  orderStatus: string;
  createdAt: string;
}

export interface OrdersResponse {
  accountNumber: string;
  count: number;
  orders: CustomerOrder[];
}

export interface CreateOrderRequest {
  accountNumber: string;
  channel: string;
  vin: string;
  orderType: string;
}

const ORDER_TYPES = ['PARTS', 'RECALL', 'WARRANTY'] as const;

export function buildFakeOrder(accountNumber: string, channel: string): CreateOrderRequest {
  const stamp = Date.now().toString().slice(-11);
  const orderType = ORDER_TYPES[Math.floor(Math.random() * ORDER_TYPES.length)];
  return {
    accountNumber,
    channel,
    vin: `1G1FAK${stamp}`,
    orderType
  };
}
