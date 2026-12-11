import { Routes } from '@angular/router';
import { CustomerDetail } from './customer-detail';
import { CustomerList } from './customer-list';
import { FulfillmentsHome } from './fulfillments-home';
import { OrdersHome } from './orders-home';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'customers' },
  { path: 'customers', component: CustomerList },
  { path: 'customers/:accountNumber', component: CustomerDetail },
  { path: 'orders', component: OrdersHome },
  { path: 'fulfillments', component: FulfillmentsHome }
];
