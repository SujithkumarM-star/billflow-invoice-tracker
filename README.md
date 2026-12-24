# BillFlow — GST Invoice & Payment Tracker

A full-stack small-business billing and accounts-receivable platform built with **Java Spring Boot**, **Spring Data JPA**, **OpenPDF**, and a modern FinTech dashboard UI. Designed to eliminate manual spreadsheet GST calculations and track overdue client payments in real time.

## Key Features
- **Automated GST Billing:** Computes line-item subtotals, configurable GST rates (default 18%), and grand totals server-side inside `@Transactional` service methods.
- **Dynamic Overdue Detection:** Automatically flags unpaid invoices past their due date as `OVERDUE` while tracking `PAID` and `SENT` statuses.
- **Real-Time Financial Dashboard:** Displays Total Billed, Total Collected, Pending Dues, and live Collection Rate percentage via SQL `SUM` aggregations.
- **One-Click PDF Export:** Generates formatted, downloadable GST tax invoices (`application/pdf`) using OpenPDF.
- **Interactive SaaS UI:** Dark-sidebar dashboard with live search, status filter tabs, modal forms with live GST preview, and toast notifications.

## Tech Stack
- **Backend:** Java 17+, Spring Boot 3, Spring Web, Spring Data JPA (Hibernate)
- **Database:** H2 Relational Database (PostgreSQL-ready via JPA)
- **PDF Engine:** OpenPDF
- **Frontend:** HTML5, CSS3, Vanilla JavaScript (Fetch API)

## Architecture
Follows a clean 3-layer Spring Boot architecture:
`Frontend (HTML/JS)` -> `Controller (REST APIs)` -> `Service (GST & Overdue Logic)` -> `Repository (Spring Data JPA)` -> `Relational DB`

## REST API Endpoints
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/clients` | Create a new client |
| `GET` | `/api/clients` | List all clients |
| `POST` | `/api/invoices/{clientId}` | Create an invoice with auto GST calculation |
| `GET` | `/api/invoices` | List all invoices with dynamic overdue check |
| `PATCH` | `/api/invoices/{id}/pay` | Mark an invoice as `PAID` |
| `GET` | `/api/dashboard` | Fetch Total Billed, Collected, and Pending Dues |
| `GET` | `/api/invoices/{id}/pdf` | Download formatted GST invoice PDF |

## Run Locally
1. Clone the repository:
   ```bash
   git clone [https://github.com/YOUR-USERNAME/billflow-invoice-tracker.git](https://github.com/YOUR-USERNAME/billflow-invoice-tracker.git)
   cd billflow-invoice-tracker
   ```
2. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
3. Open `http://localhost:8080/` in your browser.