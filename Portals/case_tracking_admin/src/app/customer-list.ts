import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CustomerDirectory } from './customer-directory';

@Component({
  selector: 'app-customer-list',
  imports: [RouterLink],
  templateUrl: './customer-list.html'
})
export class CustomerList {
  readonly customers = inject(CustomerDirectory).list();
}
