# Mobile System Design Practice

These case studies help you design the Android side of a real product. Do not draw only backend boxes. Explain the screens, app modules, local database, network calls, server rules, offline behavior, and what happens when something fails.

## A 45-minute interview plan
1. Ask who will use the feature and what they need to do.
2. Ask about scale, speed, offline use, privacy, and device limits.
3. Draw the main app parts, server APIs, and how data moves.
4. Choose one difficult flow and explain its states and failure cases.
5. Explain how data is stored, refreshed, and kept in sync.
6. Name the metrics, alerts, release steps, and rollback plan.
7. Explain which other designs you considered and why you did not choose them.

## Case studies

- [Design an Android image loading library](04-image-loading-library.md) — request pipeline, memory/disk cache, decoding, cancellation, lifecycle, testing, and metrics.
- [Design an OTT video streaming app](05-ott-video-streaming.md) — HLS/DASH, adaptive bitrate, Media3, DRM, downloads, playback lifecycle, and quality metrics.

## Case 1 — Ride-hailing app

Think about a rider and driver app, live location, battery use, poor network, permission changes, and app process death.

- Keep one owner for trip state and location updates. Do not start GPS collection from every screen that displays a map.
- Save the latest confirmed trip state and any action that still needs to reach the server.
- Give each important action, such as accept or cancel, a stable ID so the server can ignore duplicate submissions.
- After reconnecting, fetch the latest trip state from the server. Do not trust old local events as the final answer.
- Check location freshness, reconnect success, battery use, and errors during an active trip.

Ask yourself: What if the socket disconnects? What if two devices change the trip? What if the app process is killed?

## Case 2 — Food delivery app

Think about restaurant discovery, search, menu, cart, checkout, and order tracking. Menus, prices, and availability can change while the user is browsing.

- Cache the feed and menu so users can browse faster. Make it clear when cached information may be old.
- Include search, location, filters, and experiment group in the cache key so unrelated results do not get mixed.
- Check price, stock, taxes, fees, and offers again on the server during checkout.
- If a payment request times out, check its status before sending it again. A timeout does not prove that the payment failed.
- Cancel old page requests when a new search starts so old results do not appear in the new list.

Check feed load time, scrolling smoothness, search time, stale menu rate, and duplicate order rate.

## Case 3 — E-commerce app

Think about product search, product details, cart, stock, delivery options, checkout, and order history.

- Product details can often be cached. Price, stock, delivery promise, and checkout approval must be checked by the server.
- When a guest signs in, merge the guest cart and account cart using clear rules. Do not simply append every item.
- Save cart changes locally if the product supports offline editing. Clearly show which changes are waiting to sync.
- If checkout times out, ask the server whether the order was created before trying again.
- Use gradual releases and a way to turn off a risky feature quickly.

## What a strong Senior/Staff answer includes

A strong answer makes assumptions clear, explains what the phone can decide and what only the server can decide, and walks through failure recovery. It also considers privacy, battery, memory, accessibility, older devices, monitoring, release safety, and team ownership.

A weak answer only lists tools and patterns. Always explain why each part is needed and what happens when it fails.

## More detailed examples

See [API examples, data models, request sequences, and sample capacity estimates](contracts-and-sequences.md). The numbers there are practice assumptions, not real company traffic figures.