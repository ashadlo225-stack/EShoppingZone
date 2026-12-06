# Demo guide (about 8 minutes)

Start everything with `.\start-all.ps1` and open http://localhost:8080. Demo logins are in the README. The login page has one-click "Auto Fill" buttons for the four roles.

## 1. Customer journey (customer1@example.com)
1. **Browse** the catalogue without logging in, open a product and read its reviews.
2. **Log in** and click the heart on two products. Open **Wishlist** (stored by `wishlist-service`, so it survives restarts).
3. **Move one item to the cart** and open the cart.
4. **Checkout**: choose an address, apply coupon `SUPER50` (needs a subtotal over ₹2,999), pay with **Wallet**.
5. Show the order page: status `CONFIRMED`, the discount, and the **delivery OTP**.
6. Open **Notifications**: "Order placed" and "Payment received" arrived through RabbitMQ and are stored with unread state. Click *Mark all read*.
7. Open **Support**, raise a ticket about the order.

## 2. Merchant (merchant@example.com)
Add a product. It is `PENDING` until an admin approves it. Show the merchant KPIs and the product's rating.

## 3. Admin (admin@eshoppingzone.com)
1. Approve the new product; it now appears in the public catalogue.
2. **Tickets**: reply to the customer's ticket and mark it resolved.
3. **Coupons**: create or deactivate a coupon (served by `coupon-service`).
4. **Moderation** and **Reports** pages.

## 4. Delivery agent (delivery@example.com)
Claim the pickup, move it to out-for-delivery, and complete it with the customer's OTP.

## 5. The architecture in one minute
- Open **http://localhost:8761** (Eureka login from `.env`): 12 services registered.
- Show an API call through the gateway: log in at `POST :8090/api/auth/login`, then call `GET :8090/api/wallets/1` with the token.
- Show the **security**: the same token on `/api/wallets/2` returns **403** (ownership check); five wrong passwords return **429** (lockout); calling `:8085` from another machine is refused.
- Stop `coupon-service` and place an order with a coupon: checkout fails with a clear message instead of ignoring the coupon.

## Likely questions
- *Why these service boundaries?* Each service owns its data: coupons and reviews were extracted from order and product so those services stay small.
- *Sync vs async?* Feign where the caller needs the answer (coupon, stock, payment); RabbitMQ events for notifications.
- *What would you improve?* The [roadmap](../README.md#roadmap): real payments, a checkout saga, CSRF, service-to-service auth.
