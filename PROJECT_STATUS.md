# Project Status

## Implemented
- Session based authentication with BCrypt, CUSTOMER and ADMIN roles, CSRF, session ID rotation on login, and account management.
- Searchable, filterable, sortable product catalogue with pagination and 36 seeded products across six categories.
- Admin product and category management, stock editing, order review, and basic store statistics.
- Persistent per customer carts with stock checks and totals calculated from database prices.
- Mock checkout with stock deduction, immutable order item snapshots, customer order history, and idempotent checkout tokens.
- React responsive storefront, local CSS product artwork, customer order details, and complete admin views in the existing dark theme.
- Customer order detail ownership checks, structured API errors, request IDs, and access logs.

## Validation
- `gradlew test`: passed, covering authentication, session rotation/logout, search/filter/sort/paging, cart mutations, checkout retries, order ownership, category management, admin authorization, and request IDs.
- `npm test -- --watchAll=false`: passed with the storefront smoke test.
- `npm run build`: passed; existing Browserslist data update notice only.
- Live backend smoke check returned all 36 products and pagination metadata with the requested `X-Request-ID` echoed.

## Notes
- Demo admin credentials: `admin` / `admin123`.
- Payments are mock only. Checkout tokens are unique per customer and reused retries return the original order.
