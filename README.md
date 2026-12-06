# 🛒 EShoppingZone

An e-commerce platform built as **13 Spring Boot microservices**: a Thymeleaf storefront, an API gateway with JWT checks, and services for profiles, catalogue, cart, orders, wallet, coupons, reviews, wishlists, support tickets and notifications. Customers, merchants, delivery agents and admins each get their own workflow.

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen) ![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0-blue) ![RabbitMQ](https://img.shields.io/badge/RabbitMQ-events-ff6600) ![MySQL](https://img.shields.io/badge/MySQL-8-blue) [![CI](https://github.com/ashadlo225-stack/EShoppingZone/actions/workflows/ci.yml/badge.svg)](https://github.com/ashadlo225-stack/EShoppingZone/actions/workflows/ci.yml)

> **Status:** working end to end as a portfolio project. Payments are simulated (wallet only), so it is not production-ready. See [Known limitations](#known-limitations) and the [Roadmap](#roadmap).

## Screenshots

| Catalogue | Product details with reviews |
| :---: | :---: |
| ![Products](docs/screenshots/01-products.png) | ![Product details](docs/screenshots/02-product-details.png) |
| **Sign in (email, Google, GitHub)** | **Register** |
| ![Login](docs/screenshots/03-login.png) | ![Register](docs/screenshots/04-register.png) |

## Contents
[Features](#features) · [Architecture](#architecture) · [Services](#services-and-ports) · [Quick start](#quick-start) · [Demo accounts](#demo-accounts) · [Security](#security) · [Testing](#testing) · [API docs](#api-docs-and-postman) · [Docker](#docker) · [Known limitations](#known-limitations) · [Roadmap](#roadmap)

## Features

| Role | What they can do |
| :--- | :--- |
| **Customer** | Browse and search, wishlist, cart, checkout with wallet or cash on delivery, coupons, track orders, delivery OTP, returns and refunds, reviews and ratings, support tickets, in-app notifications, wallet statements |
| **Merchant** | Add and edit products, manage stock, see performance KPIs and ratings, handle return requests |
| **Delivery agent** | Claim pickups, update delivery status, confirm delivery with an OTP, view earnings |
| **Admin** | Approve products and merchants, manage users and roles, coupons, moderation of reports, support desk, refunds, sales and payment reports, audit log |
| **Everyone** | Email and password login, **Continue with Google**, **Continue with GitHub**, password reset by email |

## Architecture

```mermaid
flowchart LR
    Browser["Browser"] --> Web["website-controller :8080<br/>Thymeleaf UI"]
    Client["API clients / Postman"] --> GW["api-gateway :8090<br/>JWT check, roles, ownership"]
    Eureka[("discovery-server :8761<br/>Eureka")]

    subgraph Services
        Profile["profile-service :8081<br/>auth, users, addresses"]
        Product["product-service :8082<br/>catalogue, stock"]
        Cart["cart-service :8083"]
        Order["order-service :8084<br/>checkout, returns"]
        Wallet["wallet-service :8085"]
        Notif["notification-service :8086"]
        Review["review-service :8087"]
        Coupon["coupon-service :8088"]
        Support["support-service :8089"]
        Wish["wishlist-service :8091"]
    end

    Web -- "Feign" --> Services
    GW -- "lb://" --> Services
    GW -.-> Eureka
    Services -.-> Eureka
    Order -- "validate / redeem" --> Coupon
    Order -- "pay / refund" --> Wallet
    Order -- "deduct stock" --> Product
    Cart -- "price and stock" --> Product
    Review -- "average rating" --> Product

    MQ{{"RabbitMQ<br/>eshopping.exchange"}}
    Order -- "order events" --> MQ
    Wallet -- "payment / top-up events" --> MQ
    MQ -- "consumes" --> Notif
```

- **Database per service**: 10 MySQL schemas, no shared tables.
- **Synchronous calls** (OpenFeign) where an answer is needed, for example coupon validation or stock deduction.
- **Asynchronous events** (RabbitMQ topic exchange) for things that can happen later: order placed, status changed, payment received, wallet credited. `notification-service` turns these into a per-user inbox.
- **Single entry point for API clients**: the gateway validates the JWT once, applies role and ownership rules and forwards `X-User-*` headers. Routes use Eureka names.

### Checkout flow
```mermaid
sequenceDiagram
    participant C as Customer
    participant W as website
    participant O as order-service
    participant K as coupon-service
    participant P as product-service
    participant L as wallet-service
    participant Q as RabbitMQ
    participant N as notification-service
    C->>W: Place order (cart, address, coupon, WALLET)
    W->>O: POST /api/orders
    O->>K: validate coupon
    O->>L: pay (wallet)
    O->>P: deduct stock
    O->>K: record coupon usage
    O-->>W: order CONFIRMED + delivery OTP
    O--)Q: OrderCreated
    L--)Q: PaymentSuccessful
    Q--)N: store notifications
```

## Services and ports

| Service | Port | Responsibility |
| :--- | :--- | :--- |
| `website-controller` | 8080 | Storefront (Thymeleaf), sessions, Google/GitHub login |
| `api-gateway` | 8090 | JWT validation, role and ownership rules, routing through Eureka |
| `discovery-server` | 8761 | Eureka registry (basic auth) |
| `profile-service` | 8081 | Login and JWT, users, addresses, admin audit log, login lockout |
| `product-service` | 8082 | Catalogue, categories, stock, approval workflow |
| `cart-service` | 8083 | Cart with authoritative pricing |
| `order-service` | 8084 | Checkout, order lifecycle, delivery OTP, returns and refunds |
| `wallet-service` | 8085 | Wallet balance and transaction ledger |
| `notification-service` | 8086 | Consumes RabbitMQ events into a read/unread inbox |
| `review-service` | 8087 | Reviews, rating summaries, content reports |
| `coupon-service` | 8088 | Coupons, per-customer limits, redemption tracking |
| `support-service` | 8089 | Support tickets and admin replies |
| `wishlist-service` | 8091 | Customer wishlists |

## Quick start

**Prerequisites:** JDK 17, MySQL 8 on `3306`, RabbitMQ on `5672`.

```powershell
Copy-Item .env.example .env      # set DB_PASSWORD, JWT_SECRET (openssl rand -hex 32), EUREKA_PASSWORD
.\start-all.ps1 -Build           # build, start all 13 services in order, print a status table
.\stop-all.ps1                   # stop everything
```

Open **http://localhost:8080**. Logs go to `logs/`. Skip `-Build` on later runs if the code has not changed.
The gateway needs about a minute after a restart to learn the registry.

Optional settings in `.env`: `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` (Continue with Google), `GITHUB_CLIENT_ID` / `GITHUB_CLIENT_SECRET`, `MAIL_USERNAME` / `MAIL_PASSWORD` (password-reset emails), `SEED_DEMO_DATA`, `SWAGGER_ENABLED`.

**Google sign-in:** create an OAuth client (Web application) in the [Google Cloud console](https://console.cloud.google.com/apis/credentials) with redirect URI `http://localhost:8080/oauth2/callback/google`. **GitHub:** create an OAuth app with callback `http://localhost:8080/oauth2/callback/github`. Until configured, the buttons show a friendly "not configured" message.

## Demo accounts

Seeded on first start (`SEED_DEMO_DATA=true`):

| Role | Email | Password |
| :--- | :--- | :--- |
| Customer | `customer1@example.com` | `password123` |
| Customer | `customer2@example.com` | `password123` |
| Merchant | `merchant@example.com` | `merchant123` |
| Delivery agent | `delivery@example.com` | `delivery123` |
| Admin | `admin@eshoppingzone.com` | `admin123` (or `ADMIN_PASSWORD`) |

25 products across 6 categories are seeded, plus coupons such as `SUPER50` (50% off orders over ₹2,999, capped at ₹1,500, once per customer). Every wallet starts with a ₹10,000 demo credit. A guided walkthrough is in [docs/DEMO-GUIDE.md](docs/DEMO-GUIDE.md).

## Security

Implemented basics (details in [docs/SECURITY.md](docs/SECURITY.md)):
JWT validation at the gateway, role rules, **ownership checks** (a customer cannot use another customer's id in a path), **login lockout** after 5 failed attempts, internal services reachable only on loopback or the Docker network, HttpOnly/SameSite session cookie and security headers, no stack traces in API responses, Eureka behind basic auth, password rule (8+ characters with a letter and digit), verified-email-only social login, and no secrets in the repository (`.env` is git-ignored, CI runs a secret scan).

## Testing

```powershell
.\mvnw.cmd verify        # unit tests for every module (Mockito) 
```
The GitHub Actions workflow runs the same build and a secret scan on every push. End-to-end checks used during development are in `scripts/verify/`.

## API docs and Postman

- Swagger UI per service: `http://localhost:808x/swagger-ui.html` (set `SWAGGER_ENABLED=false` to hide it).
- Import `postman/EShoppingZone-Gateway.postman_collection.json` (calls everything through the gateway; the login request stores the token). The older `postman/EShoppingZone.postman_collection.json` calls the first five services directly.

## Docker

```bash
cp .env.example .env            # fill in DB_PASSWORD, JWT_SECRET, EUREKA_PASSWORD
./mvnw clean package -DskipTests
docker compose up --build
```
Only the website (8080) and gateway (8090) are published; the other services talk over the Docker network.

## Known limitations
- Payments are simulated: wallet top-ups and the welcome credit are demo money, there is no payment provider.
- Services trust their callers; only the gateway validates JWTs, so keep the other ports private.
- Checkout calls cart, stock, wallet and coupon in sequence without a distributed transaction (no saga yet).
- The gateway cannot check a customer id that is inside a request body.
- CSRF tokens are not enabled on the website forms yet.
- Schemas are created with `ddl-auto: update`; there are no Flyway migrations yet.

## Roadmap
- [ ] Real payment gateway with webhooks and idempotent top-ups
- [ ] CSRF protection and service-to-service authentication
- [ ] Feign clients resolved through Eureka with timeouts and circuit breakers
- [ ] Checkout saga with compensation (restore stock and coupon on payment failure)
- [ ] Flyway migrations and Testcontainers integration tests
- [ ] `delivery-service` and `reporting-service` extracted from order-service and the website

## License
MIT, see [LICENSE](LICENSE).
