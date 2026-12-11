# Case Tracking Administration

Angular portal for the case-tracking APIs. Customers, orders, and fulfillments each keep a top bar and a left bar.

From the repository root:

```bash
npm run local:middleware-portals:all:start
npm run local:middleware-portals:all:status
npm run local:middleware-portals:all:stop
```

`start` brings up the three APIs, waits until each health check is up, then starts this portal on port 4200.

Portals alone:

```bash
npm run local:portals:all:start
npm run local:portals:all:stop
npm run local:portals:all:status
```
