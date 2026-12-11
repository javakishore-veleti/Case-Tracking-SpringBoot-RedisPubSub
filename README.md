# Case Tracking Redis Pub/Sub

Three independently deployable Spring Boot services share one Redis channel. Creating an order publishes `ORDER_CREATED`. The quals service drops its Redis cache. The fulfillment service logs the message.

| Service | Port | Schema in the `postgres` database |
| --- | --- | --- |
| `case-quals-api` | 8081 | `case_qual_db` |
| `case-orders-api` | 8082 | `case_orders_db` |
| `case-orders-fulfillment-api` | 8083 | `case_orders_fulfill_db` |

Base package for every service: `com.jk.labs.redis.pubsub.case_tracking`.

## Closed layers

Business calls move in one direction: `api` → `facades/<concept>` → `facades/<concept>/tasks` → `dao`.

Facades and tasks take one context object. They do not take channel, account number, or other fields as separate arguments.

- Input inside the context is a `Req` type, such as `GetCustomerQualsReq` and `CreateOrderReq`.
- The value returned through the layers is a `Resp` type, such as `CustomerQualResp` and `OrderResp`.
- The HTTP body is a separate type defined with the OpenAPI document, such as `CustomerQualificationsResponse` and `OrderCreatedResponse`.

Redis cache handlers stay in each service's `handlers` package. Publishers live in `handlers.redis.publish`. Order-created subscribers live in `handlers.redis.subscribers.order_create`. The task in that package deletes the cache key that service wrote for the account number on the event. Keys are `{service-name}:{domain}:cachekey:{accountNumber}`: `case-quals-api:quals:cachekey:ACC-1001`, `case-orders-api:orders:cachekey:ACC-1001`, and `case-orders-fulfillment-api:orders:cachekey:ACC-1001`.

## What each service does

`GET /api/v1/customer-quals?channel=WEB&accountNumber=ACC-1001` loads qualifications and calls case-orders-api `GET /api/v1/customers/{accountNumber}/orders`. The quals response and that orders payload are stored together at `case-quals-api:quals:cachekey:{accountNumber}`. The Redis eviction time is `feature.toggles.caching.get_customer_quals.eviction_time` in milliseconds. The default is `1800000` (30 minutes). The DAO returns the same 100 seeded qualification rows on every cache miss.

`GET /api/v1/customers/{accountNumber}/orders` returns that account's orders and caches the list.

`POST /api/v1/orders` inserts a row, drops that account's order cache, and publishes to `case-tracking:order-created`.

`case-quals-api` subscribes and deletes its qualification cache. `case-orders-fulfillment-api` subscribes and writes the payload to the log.

Liquibase loads the schema and the 100-row seed from numbered SQL files:

- `case-quals-api`: `001-create-customer-qual.sql`, `002-seed-customer-qual.sql`
- `case-orders-api`: `001-create-customer-order.sql`, `002-seed-customer-order.sql`
- `case-orders-fulfillment-api`: `001-baseline.sql`

OpenAPI documents are in `open-api/<service>/openapi.yaml`.

## Run locally

Prerequisites: JDK 21, Maven, Redis on `localhost:6379`, and Postgres when using the `local-postgres` profile.

```bash
npm run local:middleware:apis:build:all
npm run local:middleware:apis:all:start
npm run local:middleware:apis:all:run:local-containers
npm run local:middleware:apis:all:status
npm run local:middleware:apis:all:stop
```

`build:all` runs `app_build.sh` in each module, which runs `mvn clean install` for that service.

`start` runs each module's `app_start.sh`, which calls `app_run.sh`. `app_run.sh` always runs `mvn clean install -DskipTests` and then starts the service with the Spring profile `local-dev` (`application-local-dev.yaml`, in-memory H2).

`local:middleware:apis:all:run:local-containers` runs `app_run_local_containers.sh` in each module. That script also clean-installs with tests skipped, then starts the service with the Spring profile `local-postgres` (`application-local-postgres.yaml`). It connects to the existing `postgres` database. Each service creates its schema when the schema is missing.

Postgres connection settings come from `POSTGRES_HOST`, `POSTGRES_PORT`, `POSTGRES_DB`, `POSTGRES_USER`, and `POSTGRES_PASSWORD`. Defaults are `localhost`, `5432`, `postgres`, `postgres`, and `postgres`. Redis host and port come from `REDIS_HOST` and `REDIS_PORT`.

```bash
curl "http://localhost:8081/api/v1/customer-quals?channel=WEB&accountNumber=ACC-1001"
curl "http://localhost:8082/api/v1/customers/ACC-1001/orders"
curl -X POST "http://localhost:8082/api/v1/orders" \
  -H "content-type: application/json" \
  -d '{"accountNumber":"ACC-1001","channel":"WEB","vin":"1G1ORD00000000101","orderType":"PARTS"}'
```

Seeded orders are spread across accounts `ACC-1001` through `ACC-1010`.
