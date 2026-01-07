import { CommonModule } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { interval, Observable, startWith, switchMap } from 'rxjs';
import { OrderResponse } from '../../models/order.model';
import { OrderService } from '../../services/order.service';

@Component({
  selector: 'app-order-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './order-list.html',
  styleUrl: './order-list.scss',
})
export class OrderListComponent implements OnInit {
  private orderService = inject(OrderService);

  orders$!: Observable<OrderResponse[]>;

  ngOnInit(): void {
    this.orders$ = interval(3000).pipe(
      startWith(0),
      switchMap(() => this.orderService.getOrders())
    );
  }

  getStatusBadge(status: string): string {
    switch (status) {
      case 'PENDING':
        return 'badge bg-warning text-dark';
      case 'PROCESSED':
        return 'badge bg-success';
      case 'ERROR':
        return 'badge bg-danger';
      default:
        return 'badge bg-secondary';
    }
  }
}
