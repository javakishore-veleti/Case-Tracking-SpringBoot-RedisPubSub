import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DestroyRef } from '@angular/core';
import { CaseApi } from './case-api';
import { CustomerDirectory } from './customer-directory';
import { httpErrorMessage } from './http-error';
import { CustomerOrder, buildFakeOrder } from './models';
import { AccBodyDirective, AccHeaderDirective, PagedAccordion } from './paged-accordion';

@Component({
  selector: 'app-fulfillments-home',
  imports: [PagedAccordion, AccHeaderDirective, AccBodyDirective],
  templateUrl: './fulfillments-home.html'
})
export class FulfillmentsHome {
  private readonly api = inject(CaseApi);
  private readonly destroyRef = inject(DestroyRef);

  readonly customers = inject(CustomerDirectory).list();
  readonly accountNumber = signal(this.customers[0].accountNumber);
  readonly creating = signal(false);
  readonly notice = signal('');
  readonly error = signal('');
  readonly createdOrders = signal<CustomerOrder[]>([]);
  readonly trackOrder = (item: CustomerOrder): string => item.orderId;

  selectedChannel(): string {
    return this.customers.find((customer) => customer.accountNumber === this.accountNumber())?.channel ?? 'WEB';
  }

  choose(event: Event): void {
    this.accountNumber.set((event.target as HTMLSelectElement).value);
  }

  createFakeOrder(): void {
    if (this.creating()) {
      return;
    }
    const request = buildFakeOrder(this.accountNumber(), this.selectedChannel());
    this.creating.set(true);
    this.error.set('');
    this.notice.set('');
    this.api.createOrder(request).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (created) => {
        this.createdOrders.update((current) => [created, ...current]);
        this.notice.set(`Created ${created.orderNumber} for ${created.accountNumber}.`);
        this.creating.set(false);
      },
      error: (error: unknown) => {
        this.error.set(httpErrorMessage(error));
        this.creating.set(false);
      }
    });
  }
}
