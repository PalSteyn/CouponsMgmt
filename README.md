# Coupons Management API

This project implements a coupon management API in Java Spring Boot with PostgreSQL. It supports cart-wise, product-wise, and a basic BxGy coupon type.

## What I implemented

- REST endpoints:
  - POST /coupons - create coupon
  - GET /coupons - list coupons
  - GET /coupons/{id} - get coupon
  - PUT /coupons/{id} - update coupon
  - DELETE /coupons/{id} - delete coupon
  - POST /applicable-coupons - list applicable coupons for a cart
  - POST /apply-coupon/{id} - apply a coupon to a cart

- Data model: `Coupon` entity storing `detailsJson` as flexible JSON for different coupon types.
- Evaluation logic:
  - Cart-wise: percentage discount if cart total > threshold
  - Product-wise: percentage discount on matching product
  - BxGy: basic buy-array/get-array logic with repetition_limit — matches simple cases where cart contains products with given quantities. Free product value is computed using price present in cart.

## How to run

Prerequisites: Java 17, Maven, Docker (for Postgres) or a running Postgres instance.

docker compose up -d
1. Prepare Postgres (no Docker required)

You can run Postgres however you prefer (Homebrew, system package, managed). Create a database `coupons_db` and a user `postgres` with password `postgres`, or set environment variables to match your setup.

Example (Homebrew on macOS):

```bash
# install postgres if needed
brew install postgresql
brew services start postgresql
createdb coupons_db
# optionally set password for postgres user
psql -c "ALTER USER postgres WITH PASSWORD 'postgres';"
 # Coupons Management API

This repository implements a coupons management service in Java Spring Boot. The implementation focuses on three coupon families: cart-wise, product-wise, and BxGy (Buy X Get Y). The README below maps each case you supplied to current status (Implemented / Partially implemented / Not implemented) and provides a concise reference for limitations and next steps.

## Summary of currently implemented features
- Coupon CRUD endpoints (POST/GET/PUT/DELETE `/coupons`).
- Evaluation endpoints: POST `/applicable-coupons` and POST `/apply-coupon/{id}`.
- Cart-wise threshold percentage discount (example: 10% off on carts over Rs.100).
- Product-wise single-product percentage discount.
- Basic BxGy with `buy_products`, `get_products`, and `repetition_limit` (free value computed using cart prices only).
- Expiry support: coupons expire; when `expiresAt` is not provided on create, the system defaults to one week from now.

## API endpoints
- POST /coupons — create coupon
- GET /coupons — list coupons
- GET /coupons/{id} — get coupon
- PUT /coupons/{id} — update coupon
- DELETE /coupons/{id} — delete coupon
- POST /applicable-coupons — returns list of applicable coupons for a provided cart
- POST /apply-coupon/{id} — applies a coupon to a provided cart and returns updated cart info

## Mapping of requested cases to implementation status
Each bullet below corresponds to the cases you listed. Short status and a one-line rationale are given.

1) Cart-wise Coupons
- Threshold-based percentage discount: IMPLEMENTED (10% over Rs.100 example exists).
- Fixed amount discount (e.g., Rs.50 off over Rs.200): PARTIALLY IMPLEMENTED — system stores flexible `details` and can support fixed-amount logic, but no explicit sample DTO handler enforces fixed-amount in current evaluators; trivial to add.
- Tiered discounts (5% / 10% / 15% by ranges): NOT IMPLEMENTED — requires tier structure parsing and evaluator logic.
- Maximum discount cap (e.g., 10% with max Rs.100): NOT IMPLEMENTED — evaluator would need cap handling.
- Minimum items requirement (15% off if >5 items and total>Rs.150): NOT IMPLEMENTED — cart item-count checks are not implemented in cart-wise evaluator.
- Weight-based discounts (5% if weight > 10kg): NOT IMPLEMENTED — cart item weight not modeled; cart must include weight metadata and evaluator added.
- Category-wise cart minimum (Rs.30 off if electronics total > Rs.300): NOT IMPLEMENTED — product/category metadata not currently used; evaluator must aggregate by category.
- Free shipping coupons (free delivery on orders above Rs.500): NOT IMPLEMENTED — shipping is out of scope; could be represented as metadata in response.
- Progressive discounts (1% per Rs.100): NOT IMPLEMENTED — requires arithmetic evaluator with caps.

2) Product-wise Coupons
- Single product percentage discount (20% on Product A): IMPLEMENTED (single-product percent supported).
- Single product fixed discount (Rs.25 off Product B): PARTIALLY IMPLEMENTED — storage supports this, evaluator needs a small addition.
- Multi-product discounts (15% on A, B, or C): PARTIALLY IMPLEMENTED — current evaluator supports one product id; extending to a list is straightforward.
- Category-based discounts (20% off electronics): NOT IMPLEMENTED — needs category metadata in cart items and evaluator.
- Brand-based discounts (10% off Nike): NOT IMPLEMENTED — needs brand metadata.
- Quantity-based product discounts (Buy 2+, 25% off each): NOT IMPLEMENTED — requires quantity thresholds in evaluator.
- Bulk discount tiers (3-5 -> 5%, 6+ -> 10%): NOT IMPLEMENTED — requires tier logic per product.
- Attribute-based discounts (e.g., color): NOT IMPLEMENTED — requires attribute metadata in cart items.
- Price range discounts (20% for products priced 100–500): NOT IMPLEMENTED — evaluator needs to check per-item price ranges.
- Seasonal product discounts: NOT IMPLEMENTED — requires product launch/season metadata or external flags.
- Bundle discounts (buy laptop + mouse -> 10% off mouse): NOT IMPLEMENTED — bundle detection logic needed.
- New product discounts (25% if launched within 30 days): NOT IMPLEMENTED — requires product launch date metadata.

3) BxGy Coupons
- Simple BxGy (buy 2 from [X,Y,Z], get 1 from [A,B,C] free): IMPLEMENTED (basic).
- Repetition limits (max 3 applications): IMPLEMENTED (repetition_limit supported in details).
- Hierarchical BxGy (buy premium -> get basic): PARTIALLY IMPLEMENTED — basic matching present; more explicit priority rules are not.
- Cross-category BxGy: PARTIALLY IMPLEMENTED — possible if cart items carry category and evaluator extended.
- Graduated BxGy (buy 2->1, buy 4->3): NOT IMPLEMENTED — requires graduated rule encoding.
- Mixed quantity BxGy (buy 1 expensive + 2 cheap -> get 1 medium): NOT IMPLEMENTED — complex matching logic required.
- Conditional BxGy (only if cart total > Rs.200): PARTIALLY IMPLEMENTED — evaluator can check totals if `details` contains the condition; not standardized.
- Percentage discount on Y instead of free Y: NOT IMPLEMENTED — evaluator must support percentage-on-get.
- Choice-based Get: NOT IMPLEMENTED — requires UI/selection flow; evaluator could compute options.
- Same product BxGy (buy 3 same -> get 1 free): PARTIALLY IMPLEMENTED — if `buy_products`/`get_products` reference same product, basic logic may apply; needs explicit support for same-product counts.
- Time-sensitive BxGy (buy today, get Y tomorrow): NOT IMPLEMENTED — requires cross-order linking and delayed fulfillment.

4) Advanced Coupon Types (Combination / Time / User / Geographic)
- Stackable coupons: NOT IMPLEMENTED — no stacking conflict resolution logic.
- Non-stackable / partial stacking: NOT IMPLEMENTED.
- Flash sales / day-specific / happy hour / early bird: PARTIALLY IMPLEMENTED — expiry and `expiresAt` exist; evaluator lacks hour/day scoping.
- First-time buyer / loyalty tiers / birthday / personalized / referral: NOT IMPLEMENTED — requires user context and history.
- Location-based / shipping zone / international restrictions: NOT IMPLEMENTED — requires geo/context data and shipping model.

5) Coupon Constraints and Validations
- Expiration dates: IMPLEMENTED.
- Start dates: NOT IMPLEMENTED (no `startsAt` field currently enforced).
- Usage windows (hour ranges) & cooldown periods: NOT IMPLEMENTED.
- Per-user limits / global limits / periodic limits / concurrent usage limits: NOT IMPLEMENTED.
- Inclusion/exclusion lists and product/category constraints: PARTIALLY IMPLEMENTED — inclusion by product id exists; category/brand exclusions need metadata and evaluator changes.
- Minimum quantity per product: NOT IMPLEMENTED.
- Payment method / shipping method restrictions: NOT IMPLEMENTED.

## Limitations
- Monetary calculations use `double` (not `BigDecimal`). For production, migrate to `BigDecimal` and include currency and rounding rules.
- Cart item model must include `productId`, `quantity`, and `price`. Additional metadata (category, brand, weight, color, launchDate, attributes) is not present by default — include these in the cart payload or add a product-service lookup to support category/brand/attribute-based rules.
- Product metadata is not available from the service. Many extended cases (category discounts, brand discounts, weight-based rules, seasonal/new-product rules) require these attributes.
- BxGy behavior is limited:
  - Free-value is applied only when the get-product already exists in the cart; the service does not auto-add free items.
  - Complex BxGy variants (cross-category, mixed-quantity, graduated rules, choice-based gets) are not implemented and require richer evaluator logic plus product metadata.
  - For complex BxGy and bundle rules, consider using a small business-rules engine or DSL instead of ad-hoc JSON shapes.
- No per-customer or global redemption tracking; usage counters, rate limits, and concurrency-safe counters are not implemented (race conditions possible under heavy load).
- No stacking/conflict resolution between multiple coupons; stackability policies are not modeled.
- No authentication, no coupon code uniqueness constraints, no admin auditing or redemption history.

## Quick start
1. Start Postgres or use an existing instance (macOS Homebrew example):

```bash
brew install postgresql
brew services start postgresql
createdb coupons_db
psql -c "ALTER USER postgres WITH PASSWORD 'postgres';"
```

2. Run the app (override env vars as needed):

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/coupons_db
export SPRING_DATASOURCE_USERNAME=your db username
export SPRING_DATASOURCE_PASSWORD=your db password
mvn clean package
java -jar target/coupons-0.0.1-SNAPSHOT.jar
```

## Tests
- Unit and integration tests are in `src/test/java` and use an in-memory H2 DB. Run with `mvn test`.

## Next steps (recommended priority)
1. Wire evaluator strategy map into `CouponEvaluationService` and run full test suite.
2. Migrate monetary math to `BigDecimal`.
3. Add product metadata fields to cart items (category, brand, weight, color, launchDate) and implement category/brand/attribute evaluators.
4. Implement start dates, time windows, and hour-of-day validations.
5. Add usage counters (per-user, global) with transactional safeguards.
6. Add stacking/combination rules and code uniqueness for redeemable coupons.


Basic (implemented)
- Simple BxGy: Buy specified number from buy-list, get specified number from get-list free (IMPLEMENTED basic, limited)
- Repetition limits: Maximum N applications per cart (IMPLEMENTED via repetition_limit)

Extended (deferred)
- Hierarchical BxGy: Buy 3 premium items, get 1 basic item free (NOT IMPLEMENTED — requires product tier metadata)
- Cross-category BxGy: Buy 2 electronics, get 1 accessory free (NOT IMPLEMENTED — needs category data)
- Graduated BxGy: Buy 2 get 1, Buy 4 get 3, Buy 6 get 5 (NOT IMPLEMENTED — needs expressive rule mapping)
- Mixed quantity BxGy: Buy 1 expensive + 2 cheap items, get 1 medium item free (NOT IMPLEMENTED — complex matching)
- Conditional BxGy: BxGy only applies if cart total > Rs.200 (NOT IMPLEMENTED — simple extra condition)
- Percentage discount on Y: Instead of free Y, get 50% off on Y items (NOT IMPLEMENTED — evaluator variant)
- Choice-based Get: Buy X, choose any 1 item from category Y for free (NOT IMPLEMENTED — requires UI/UX flow)
- Same product BxGy: Buy 3 same product, get 1 free (BOGO variations) (PARTIALLY — can be handled by buy-list/get-list if inputs express same id)
- Time-sensitive BxGy: Buy X today, get Y free tomorrow (NOT IMPLEMENTED — requires scheduled fulfillment integration)

Complexity notes: The more flexible the BxGy (cross-category, mixed quantity, choice-based), the more the system needs product metadata and a richer evaluation engine. Some variants require UI interaction (choose free item) or fulfillment changes (schedule free items).


