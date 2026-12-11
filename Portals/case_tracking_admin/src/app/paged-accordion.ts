import { NgTemplateOutlet } from '@angular/common';
import { Component, Directive, TemplateRef, computed, contentChild, effect, inject, input, signal, untracked } from '@angular/core';

@Directive({ selector: 'ng-template[appAccHeader]' })
export class AccHeaderDirective {
  readonly template = inject(TemplateRef);
}

@Directive({ selector: 'ng-template[appAccBody]' })
export class AccBodyDirective {
  readonly template = inject(TemplateRef);
}

@Component({
  selector: 'app-paged-accordion',
  imports: [NgTemplateOutlet],
  templateUrl: './paged-accordion.html'
})
export class PagedAccordion<T> {
  readonly items = input.required<readonly T[]>();
  readonly pageSize = input(10);
  readonly track = input.required<(item: T) => string>();
  readonly emptyLabel = input('Nothing to show.');

  readonly headerDir = contentChild(AccHeaderDirective);
  readonly bodyDir = contentChild(AccBodyDirective);

  readonly page = signal(1);
  readonly openKey = signal<string | null>(null);

  readonly pageCount = computed(() => Math.max(1, Math.ceil(this.items().length / this.pageSize())));
  readonly pages = computed(() => Array.from({ length: this.pageCount() }, (_, index) => index + 1));
  readonly pageItems = computed(() => {
    const start = (this.page() - 1) * this.pageSize();
    return this.items().slice(start, start + this.pageSize());
  });
  readonly rangeLabel = computed(() => {
    const total = this.items().length;
    if (total === 0) {
      return '0 of 0';
    }
    const start = (this.page() - 1) * this.pageSize() + 1;
    const end = Math.min(total, this.page() * this.pageSize());
    return `${start}–${end} of ${total}`;
  });

  constructor() {
    effect(() => {
      this.items();
      untracked(() => {
        this.page.set(1);
        this.openKey.set(null);
      });
    });
  }

  go(next: number): void {
    const page = Math.min(this.pageCount(), Math.max(1, next));
    this.page.set(page);
    this.openKey.set(null);
  }

  toggle(item: T): void {
    const key = this.track()(item);
    this.openKey.update((current) => (current === key ? null : key));
  }

  isOpen(item: T): boolean {
    return this.openKey() === this.track()(item);
  }
}
