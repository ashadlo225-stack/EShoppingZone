# Security notes

What is implemented, how it was checked, and what is still open. This is a portfolio project: payments are simulated, so treat the open items as a to-do list before any real use.

## Implemented

| Area | Measure | Where |
| :--- | :--- | :--- |
| Authentication | JWT (HS512) issued by `profile-service`, validated once at the gateway; identity forwarded as `X-User-Id`, `X-User-Role`, `X-User-Email` (client-supplied values are stripped) | `api-gateway` |
| Authorisation | Role rules: admin desks, coupon management and catalogue writes are restricted by role | `RoutePolicy` |
| Ownership | A user can only use their own id in wallet, cart, order, wishlist, notification, ticket and profile paths; admins can use any | `RoutePolicy` |
| Brute force | 5 wrong passwords lock an email for 15 minutes (HTTP 429, message shown in the UI) | `LoginAttemptService` |
| Network exposure | Only the website (8080) and gateway (8090) accept outside connections; other services listen on loopback or the Docker network only | `start-all.ps1`, `docker-compose.yml` |
| Sessions | HttpOnly and SameSite=Lax cookie, 30 minute timeout, `Referrer-Policy`, `Permissions-Policy`, `X-Frame-Options: DENY`, `X-Content-Type-Options` | `website-controller` |
| Error handling | Clients get a short reference id; stack traces stay in the server log. Bad input returns 400, unknown paths 404, wrong methods 405 | every service |
| Infrastructure | Eureka behind basic auth, actuator limited to `health` and `info`, Swagger switchable (`SWAGGER_ENABLED`) | `discovery-server`, all services |
| Passwords | BCrypt hashes; 8+ characters with a letter and a digit | `profile-service` |
| Social login | Authorization-code flow, `state` check, only provider-verified emails accepted, same-site redirect targets only; demo bypass is off unless `OAUTH_DEMO_MODE=true` | `GoogleOAuthController`, `GitHubOAuthController` |
| Secrets | Read from a git-ignored `.env` or real environment variables; `.env.example` holds placeholders only; CI runs a secret scan | repo root |
| Demo data | `SEED_DEMO_DATA=false` skips demo users, products and coupons and creates a single admin from `ADMIN_PASSWORD` | profile, product, coupon services |

## Open items

1. **Customer id inside request bodies** (for example `POST /api/orders`) is not verified against the token. Needs a check inside `order-service`.
2. **CSRF protection** is disabled on the website; every form and AJAX call must send a token before enabling it.
3. **Service-to-service authentication**: internal services accept any caller that can reach them. Network isolation is the only control.
4. **Rate limiting** exists for login only.
5. **No real payment provider**; wallet top-ups are unlimited demo money.
6. **No Flyway migrations**; schemas use `ddl-auto: update`.

## Reporting a problem

Open an issue on the repository, or email the maintainer through the address on the GitHub profile.
