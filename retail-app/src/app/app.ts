import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { OrderFormComponent } from './components/order-form/order-form';
import { OrderListComponent } from './components/order-list/order-list';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, OrderFormComponent, OrderListComponent],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  protected readonly title = signal('retail-app');
}
