import { Injectable } from '@angular/core';
import { CustomerAccount } from './models';

const ACCOUNTS: readonly CustomerAccount[] = [
  { accountNumber: 'ACC-1001', channel: 'WEB' },
  { accountNumber: 'ACC-1002', channel: 'MOBILE' },
  { accountNumber: 'ACC-1003', channel: 'DEALER' },
  { accountNumber: 'ACC-1004', channel: 'CALL_CENTER' },
  { accountNumber: 'ACC-1005', channel: 'WEB' },
  { accountNumber: 'ACC-1006', channel: 'MOBILE' },
  { accountNumber: 'ACC-1007', channel: 'DEALER' },
  { accountNumber: 'ACC-1008', channel: 'CALL_CENTER' },
  { accountNumber: 'ACC-1009', channel: 'WEB' },
  { accountNumber: 'ACC-1010', channel: 'MOBILE' }
];

@Injectable({ providedIn: 'root' })
export class CustomerDirectory {
  list(): readonly CustomerAccount[] {
    return ACCOUNTS;
  }

  find(accountNumber: string): CustomerAccount | undefined {
    return ACCOUNTS.find((account) => account.accountNumber === accountNumber);
  }
}
