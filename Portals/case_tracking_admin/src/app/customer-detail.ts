import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { CaseApi } from './case-api';
import { CustomerDirectory } from './customer-directory';
import { httpErrorMessage } from './http-error';
import { CustomerAccount, CustomerOrder, CustomerQualification, buildFakeOrder } from './models';
import { AccBodyDirective, AccHeaderDirective, PagedAccordion } from './paged-accordion';

@Component({
  selector: 'app-customer-detail',
  imports: [RouterLink, PagedAccordion, AccHeaderDirective, AccBodyDirective],
  templateUrl: './customer-detail.html'
})
export class CustomerDetail {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(CaseApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly directory = inject(CustomerDirectory);

  readonly customer = signal<CustomerAccount | null>(null);
  readonly missing = signal(false);
  readonly qualifications = signal<CustomerQualification[] | null>(null);
  readonly orders = signal<CustomerOrder[] | null>(null);
  readonly createdOrders = signal<CustomerOrder[]>([]);
  readonly showFulfillment = signal(false);
  readonly qualsLoading = signal(false);
  readonly ordersLoading = signal(false);
  readonly creating = signal(false);
  readonly qualsError = signal('');
  readonly ordersError = signal('');
  readonly createError = signal('');
  readonly createNotice = signal('');

  readonly trackQual = (item: CustomerQualification): string => item.qualId;
  readonly trackOrder = (item: CustomerOrder): string => item.orderId;

  private qualsRequest = 0;
  private ordersRequest = 0;

  constructor() {
    this.route.paramMap.pipe(takeUntilDestroyed()).subscribe((params) => {
      const accountNumber = params.get('accountNumber') ?? '';
      const found = this.directory.find(accountNumber) ?? null;
      this.customer.set(found);
      this.missing.set(!found);
      this.qualifications.set(null);
      this.orders.set(null);
      this.createdOrders.set([]);
      this.showFulfillment.set(false);
      this.qualsError.set('');
      this.ordersError.set('');
      this.createError.set('');
      this.createNotice.set('');
    });
  }

  loadQualifications(): void {
    const account = this.customer();
    if (!account) {
      return;
    }
    const requestId = ++this.qualsRequest;
    this.qualsLoading.set(true);
    this.qualsError.set('');
    this.api.getQualifications(account.channel, account.accountNumber).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (response) => {
        if (requestId !== this.qualsRequest) {
          return;
        }
        this.qualifications.set(response.qualifications ?? []);
        this.qualsLoading.set(false);
      },
      error: (error: unknown) => {
        if (requestId !== this.qualsRequest) {
          return;
        }
        this.qualifications.set(null);
        this.qualsError.set(httpErrorMessage(error));
        this.qualsLoading.set(false);
      }
    });
  }

  loadOrders(): void {
    const account = this.customer();
    if (!account) {
      return;
    }
    const requestId = ++this.ordersRequest;
    this.ordersLoading.set(true);
    this.ordersError.set('');
    this.api.getOrders(account.accountNumber).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (response) => {
        if (requestId !== this.ordersRequest) {
          return;
        }
        this.orders.set(response.orders ?? []);
        this.ordersLoading.set(false);
      },
      error: (error: unknown) => {
        if (requestId !== this.ordersRequest) {
          return;
        }
        this.orders.set(null);
        this.ordersError.set(httpErrorMessage(error));
        this.ordersLoading.set(false);
      }
    });
  }

  openFulfillment(): void {
    this.showFulfillment.set(true);
  }

  createFakeOrder(): void {
    const account = this.customer();
    if (!account || this.creating()) {
      return;
    }
    const request = buildFakeOrder(account.accountNumber, account.channel);
    this.showFulfillment.set(true);
    this.creating.set(true);
    this.createError.set('');
    this.createNotice.set('');
    this.api.createOrder(request).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (created) => {
        this.createdOrders.update((current) => [created, ...current]);
        this.createNotice.set(
          `Created ${created.orderNumber} for ${created.accountNumber}. Fulfillment receives ORDER_CREATED on case-tracking:order-created.`
        );
        this.creating.set(false);
        if (this.orders() !== null) {
          this.loadOrders();
        }
      },
      error: (error: unknown) => {
        this.createError.set(error instanceof HttpErrorResponse ? httpErrorMessage(error) : httpErrorMessage(error));
        this.creating.set(false);
      }
    });
  }
}
