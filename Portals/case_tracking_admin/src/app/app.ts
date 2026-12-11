import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';

interface SectionLink {
  label: string;
  path: string;
  exact: boolean;
}

interface Section {
  id: string;
  label: string;
  path: string;
  match: string;
  links: SectionLink[];
}

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  private readonly router = inject(Router);

  readonly sections: readonly Section[] = [
    {
      id: 'customers',
      label: 'Customers',
      path: '/customers',
      match: '/customers',
      links: [{ label: 'All customers', path: '/customers', exact: true }]
    },
    {
      id: 'orders',
      label: 'Orders',
      path: '/orders',
      match: '/orders',
      links: [{ label: 'Order workspace', path: '/orders', exact: true }]
    },
    {
      id: 'fulfillments',
      label: 'Fulfillments',
      path: '/fulfillments',
      match: '/fulfillments',
      links: [{ label: 'Create fake order', path: '/fulfillments', exact: true }]
    }
  ];

  private readonly url = toSignal(
    this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd),
      map((event) => event.urlAfterRedirects)
    ),
    { initialValue: this.router.url }
  );

  readonly activeSection = computed(() => {
    const url = this.url();
    return this.sections.find((section) => url.startsWith(section.match)) ?? this.sections[0];
  });
}
