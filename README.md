# Sole Mates — Native Android Store

[![Android Studio](https://img.shields.io/badge/Android%20Studio-1976D2?logo=androidstudio&logoColor=fff)](#)
[![Kotlin](https://img.shields.io/badge/Kotlin-%237F52FF.svg?logo=kotlin&logoColor=white)](#)
![Database](https://img.shields.io/badge/SQLite-%2307405e.svg?logo=sqlite&logoColor=white)
[![Android](https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white)](#)

A native Android storefront built in Kotlin, backed by a local Room (SQLite) database. Browse a
catalogue of ~50 products across 11 categories, filter by category and product name, and build a
cart whose quantities and totals stay synchronised across screens.

<p align = center>
<img src="docs/screenshots/demo.gif" width="400">
</p>

| Catalogue | Search & Filter | Cart |
|---|---|---|
| ![Product catalogue](docs/screenshots/catalog.png) | ![Search and category filter](docs/screenshots/filtered.png) | ![Cart with running totals](docs/screenshots/cart.png) |

---

## Features

- **Product catalogue** — RecyclerView backed by a Room-persisted product table, seeded on first
  launch with ~50 items across 11 categories.
- **Search and category filtering** — filtering happens in SQL at the DAO layer rather than against
  an in-memory list, so it scales with the table rather than the loaded page.
- **Persistent cart** — cart contents survive navigation between the catalogue and cart screens.
  Quantities set on the catalogue screen are read back and reflected in the product list.
- **Live totals** — subtotal, Ontario HST (13%), and total recalculate immediately on any
  quantity change or item removal.
- **Remote product imagery** — images are loaded from URLs at render time via Coil rather than
  bundled in the APK, keeping the binary small.
- **Modern splash screen** — uses the AndroidX `core-splashscreen` API rather than a placeholder
  activity.
- **Material 3 theming** with light and dark variants.

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.2 |
| Persistence | Room 2.8 (SQLite), KSP annotation processing |
| UI | Android Views, ConstraintLayout, CardView, RecyclerView, Material 3 |
| Image loading | Coil 2.5 |
| Concurrency | `java.util.concurrent.Executors` with explicit UI-thread marshalling |
| Build | Gradle Kotlin DSL, AGP 8.12, version catalog (`libs.versions.toml`) |
| Min / target SDK | 30 / 36 |

## Architecture

Two activities, each owning its own data access and delegating rendering to a RecyclerView adapter.
Adapters are deliberately kept free of database calls — they raise events upward through callbacks
and the hosting activity performs the work off the main thread.

```mermaid
graph TD
    A[MyApp<br/>Application] -->|clears tables on cold start| D[(Room<br/>product-database)]
    B[MainActivity<br/>catalogue] --> C[ShoeAdapter]
    C -->|onAddToCart callback| B
    B -->|ShoeDao / CartDao| D
    E[CartActivity] --> F[CartAdapter]
    F -->|increase / decrease / remove callbacks| E
    E -->|CartDao| D
    B -->|Intent| E
```

### Data model

Two entities rather than one:

- **`Shoe`** — the catalogue record: name, description, price, category, image URL.
- **`Cart`** — a line item: product reference, quantity, and a copy of the display fields.

Quantity is modelled on `Cart`, not on `Shoe`, because quantity is a property of a shopper's basket
rather than of the product itself.

### Design decisions

**Denormalised cart rows.** `Cart` was first modelled with a foreign key to `Shoe` and a Room
`@Relation`. That required JOIN queries and an extra `CartShoe` wrapper class to project the joined
result, which was disproportionate for a two-table schema. The display fields are duplicated onto
`Cart` instead. This is a deliberate tradeoff: in a production schema backed by a real product 
service, the foreign key would be correct, since duplicated data goes stale the moment
a price changes.

**Database access moved out of the adapters.** The first implementation ran DAO calls directly from
`onBindViewHolder` click handlers. Because RecyclerView recycles view holders, this produced writes
against stale bindings. Both adapters now take lambdas in their constructor and the hosting activity
owns all persistence.

**One shared executor per activity.** Initially every operation allocated a fresh
`newSingleThreadExecutor()`. Under rapid quantity changes this created contending threads and
visible lag. `CartActivity` now holds a single executor, which also serialises reads and writes and
removes a class of race between a write and the refresh that follows it.

**Cart reset moved to `Application.onCreate`.** Clearing the cart from activity lifecycle callbacks
meant it emptied whenever the user navigated between screens, since `onCreate`/`onDestroy` fire on
every activity transition. Moving `clearAllTables()` into a custom `Application` subclass scopes the
reset to a genuine cold start.

**No main-thread database access.** Room's `allowMainThreadQueries()` is never enabled. Every query
runs on a background executor and results are posted back with `runOnUiThread`.

## Running it

Requires Android Studio (Ladybug or newer) and JDK 11+.

```bash
git clone https://github.com/<your-username>/<repo-name>.git
```

Open the project in Android Studio, let Gradle sync, and run on an emulator or device on API 30 or
above. The catalogue seeds itself on first launch — no setup or credentials needed.

Product images are fetched over the network, so the emulator needs internet access. Everything else
works offline.

To build from the command line:

```bash
./gradlew assembleDebug          # APK at app/build/outputs/apk/debug/
./gradlew test                   # unit tests
```

## Known limitations

Some are assignment constraints and some are things I would change:

- **The cart is wiped on every cold start.** This was a requirement of the original assignment
  brief. Persisting it across launches would be a one-line change (removing the `clearAllTables()`
  call in `MyApp`).
- **No checkout or payment.** The checkout button confirms the total and stops there. Integrating a
  real payment provider was out of scope for a demo with fictional inventory.
- **Adapters call `notifyDataSetChanged()`** rather than diffing. `DiffUtil` would give correct
  item-level animations and avoid rebinding the full list.
- **Per-item quantity state in `ShoeAdapter` is keyed by adapter position.** It is rebuilt on every
  data change so it behaves correctly today, but position-keyed state is fragile and should be keyed
  by product ID.
- **Threading uses raw executors rather than coroutines.** Room supports `suspend` DAO functions and
  `Flow`; migrating would remove the manual `runOnUiThread` calls and let the cart totals observe the
  database instead of being re-queried after each write.
- **No `ViewModel`.** State lives in the activities, so a configuration change re-queries and resets
  transient UI state.
- **`fallbackToDestructiveMigration()`** is enabled. Acceptable for seeded demo data; unacceptable
  for real user data.

## Credits

Product photography is sourced from [Pixabay](https://pixabay.com) under the Pixabay Content
License; individual photographer credits are recorded inline in `MainActivity.loadInventory()`.
The background image is *Wonderful Pink Clouds in Sky at Sunset* by Dapo Abideen, via
[Pexels](https://www.pexels.com/photo/wonderful-pink-clouds-in-sky-at-sunset-5677459/).

Product names and descriptions are fictional. This is a demonstration application and is not
affiliated with any of the brands referenced.
