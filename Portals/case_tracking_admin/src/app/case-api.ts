import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { CreateOrderRequest, CustomerOrder, OrdersResponse, QualificationsResponse } from './models';

@Injectable({ providedIn: 'root' })
export class CaseApi {
  private readonly http = inject(HttpClient);

  getQualifications(channel: string, accountNumber: string) {
    const params = new HttpParams().set('channel', channel).set('accountNumber', accountNumber);
    return this.http.get<QualificationsResponse>('/quals-api/api/v1/customer-quals', { params });
  }

  getOrders(accountNumber: string) {
    return this.http.get<OrdersResponse>(
      `/orders-api/api/v1/customers/${encodeURIComponent(accountNumber)}/orders`
    );
  }

  createOrder(request: CreateOrderRequest) {
    return this.http.post<CustomerOrder>('/orders-api/api/v1/orders', request);
  }
}
