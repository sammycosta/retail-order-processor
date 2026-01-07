# Retail Order Manager - Frontend

A modern Single Page Application (SPA) built with **Angular 18+** to manage retail orders. This application serves as the client-side interface for an asynchronous backend system, demonstrating patterns like **Reactive Forms** and **Real-time Status Polling**.

## Project Overview

This project was designed to simulate a high-throughput retail environment where order processing is decoupled from order placement. The frontend handles immediate user feedback while monitoring background processes (Inventory Checks) via polling.

**Key Features**:

- **Order Placement**: Robust validation using Reactive Forms.
- **Live Dashboard**: Auto-refreshing list that tracks order status changes (`PENDING` → `PROCESSED`) without page reloads.
- **Product Inventory**: Dynamic dropdown fetching real-time stock data.
- **Modern Angular**: Built entirely with Standalone Components and the new Control Flow syntax (`@if`, `@for`).

## Tech Stack

- **Framework**: Angular 17+ (Standalone APIs)
- **Language**: TypeScript
- **State/Async**: RxJS (Observables, Interval, SwitchMap, AsyncPipe)
- **Styling**: Bootstrap 5 (CSS) + SCSS
- **Forms**: ReactiveFormsModule

## Architecture & Decisions

1. **Standalone Components**
    The application moves away from NgModule, utilizing the modern Standalone Component architecture for better tree-shaking and simplified boilerplate.

2. **Async Pipe Pattern**
    Instead of manually subscribing to Observables in the component class (which can lead to memory leaks), we utilize the | async pipe in the template. This handles subscription and unsubscription automatically.

3. **Strategy for Real-Time Updates (Short Polling)**
    **Current Implementation**: The application uses RxJS Polling (`interval(3000)`) to fetch the latest order statuses every 3 seconds.

    - *Why*? It provides a simple and robust way to demonstrate the asynchronous nature of the backend (JMS Queue processing delay) without the complexity of setting up a WebSocket broker for an MVP.

**Future Improvement**: For a production-grade high-scale scenario, this would be replaced by **WebSockets** (using STOMP over SockJS) to enable server-side push notifications, reducing network overhead.

## Project Structure

```bash
src/app
├── components/
│   ├── order-form/    # Reactive Form for creating orders
│   └── order-list/    # Dashboard with auto-refresh logic
├── models/            # TypeScript Interfaces (DTOs mirrors)
├── services/          # HTTP Logic (HttpClient injection)
├── app.ts   # Root layout
└── app.config.ts      # Global Providers (HttpClient, Router)
```

## Getting Started

### Prerequisites

- Node.js (LTS version recommended)
- Angular CLI (`npm install -g @angular/cli`)
- The Backend API running on port `8080`.

### Installation

1. Clone the repository and navigate to the frontend folder:

    ```bash
    cd retail-app
    ```

2. Install dependencies:

   ```bash
   npm install
   ```

3. Start the development server:

    ```bash
    ng serve --open
    ```

## How to Test the Async Flow

1. Open the application in your browser.
2. Fill out the **New Purchase** form and click **Complete Order**.
3. Observe the **Order History** table below.

    - **Initially**: The order appears immediately with a <span style="color:orange">PENDING</span> badge.
    - **Wait ~5 seconds**: The backend (simulating a legacy system) processes the stock.
    - **Auto-Update**: The status automatically flips to <span style="color:green">PROCESSED</span> (or <span style="color:red">ERROR</span> if stock is low) without you refreshing the page.
