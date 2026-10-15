# StockIt V1 Requirements Specification

## Version History

**Requirements document version:** 1.1  
**Target application release:** StockIt v1.0.0

| Version | Date | Status | Main changes |
|---|---|---|---|
| 1.0 | Original draft | Superseded | Initial V1 scope, web/React frontend, ingredient-based terminology, initial pantry/recipe/shopping-list requirements, and provisional REST API. |
| 1.1 | 2026-10-15 | Current | Updated to the current React Native + Expo mobile architecture; renamed the shared ingredient entity to `Item`; documented JWT/refresh-token authentication; aligned pantry requirements and endpoints with the implemented create/set/adjust/delete model; clarified canonical quantity storage and backend-owned unit conversion; added pagination, API response, persistence, migration, and integration-testing requirements; updated V1 scope and definition of done. |

---

## 1. Purpose

StockIt is a full-stack pantry and recipe management application.

The purpose of StockIt is to help users:

- keep track of food and ingredients currently available at home;
- manage recipes and their required ingredients;
- determine whether a recipe can be cooked with the current pantry contents;
- deduct ingredients when a recipe is cooked; and
- determine which ingredients need to be purchased.

StockIt V1 replaces the original desktop Java application with a client-server system consisting of:

- a React Native mobile application built with Expo and TypeScript;
- a Java/Spring Boot backend exposing a REST API; and
- a PostgreSQL database used as the persistent source of truth.

The backend owns business rules, authentication, authorization, quantity conversion, persistence, and transactional consistency. The mobile application is responsible for presentation, navigation, user interaction, and communication with the backend.

---

## 2. V1 Goals

StockIt V1 shall allow a user to:

1. Create an account and authenticate securely.
2. Maintain a digital representation of their pantry.
3. Add items to the pantry even when the item does not yet exist in the global item catalogue.
4. Set, increase, decrease, and remove pantry quantities.
5. Work with mass, volume, and count measurements.
6. Create and manage recipes.
7. Determine whether a recipe can currently be cooked.
8. Automatically deduct pantry quantities when a recipe is cooked.
9. Generate a shopping list from selected recipes and current pantry contents.
10. Persist application data in PostgreSQL.
11. Access the application through the Expo/React Native client.
12. Keep private user data isolated from other users.
13. Provide predictable API behaviour that can be covered by automated integration tests.

---

## 3. System Overview

### 3.1 Client

The V1 client shall be a React Native application using Expo and TypeScript.

The client shall:

- render the user interface;
- provide application navigation;
- collect user input;
- call the backend REST API;
- store authentication material using an appropriate client-side mechanism;
- display quantities and units returned by the backend; and
- not duplicate backend business rules such as unit-conversion logic.

### 3.2 Backend

The backend shall be implemented using Java and Spring Boot.

The backend shall be responsible for:

- authentication and authorization;
- user data isolation;
- item catalogue management;
- pantry operations;
- quantity conversion;
- recipe management;
- recipe availability calculations;
- transactional cooking operations;
- shopping-list calculations;
- persistence; and
- API validation and error responses.

### 3.3 Database

PostgreSQL shall be the persistent source of truth for application data.

Database schema changes shall be managed using Flyway migrations.

JPA/Hibernate shall validate the schema rather than create production schema implicitly.

---

## 4. Functional Requirements

## 4.1 User Accounts and Authentication

### FR-AUTH-01 — Register account

The system shall allow a user to create an account using an email address and password.

### FR-AUTH-02 — Unique email

A user email address shall uniquely identify an account.

### FR-AUTH-03 — Normalize email

The backend shall normalize email addresses consistently before storing or comparing them.

### FR-AUTH-04 — Secure password storage

Passwords shall never be stored in plaintext.

The backend shall store only a secure password hash produced by the configured Spring Security password encoder.

### FR-AUTH-05 — Login

The system shall allow a registered user to authenticate using valid credentials.

### FR-AUTH-06 — Access token

Successful authentication shall issue a short-lived JWT access token.

The access token shall identify the authenticated user.

### FR-AUTH-07 — Refresh token

Successful authentication shall also issue a refresh token that can be used to obtain a new access token without requiring the password again.

### FR-AUTH-08 — Refresh-token persistence

Refresh tokens shall be persisted in a form that does not require storing the raw token value.

### FR-AUTH-09 — Refresh-token rotation

Refreshing authentication shall rotate the refresh token rather than indefinitely reusing the same token.

### FR-AUTH-10 — Logout

The system shall allow a user to log out by invalidating the relevant refresh token.

Logout shall be safe to repeat.

### FR-AUTH-11 — Protected endpoints

Protected API endpoints shall require a valid access token.

### FR-AUTH-12 — Current user

Backend operations that access private user data shall derive the acting user from the authenticated security context rather than from a user ID supplied by the client.

### FR-AUTH-13 — User data isolation

Users shall only be able to access or modify private resources belonging to their own account.

---

## 4.2 Item Catalogue

### FR-ITEM-01 — Shared item entity

Ingredients and pantry products used by StockIt shall be represented by the shared `Item` entity.

The same `Item` shall be referenced from pantry entries and recipes rather than duplicating identity as free text.

### FR-ITEM-02 — Global catalogue

V1 shall use a global item catalogue rather than a separate copy of each item for each user.

### FR-ITEM-03 — Item identity

Each item shall have a persistent identifier.

### FR-ITEM-04 — Item name

Each item shall have a non-empty name.

Item names shall be unique according to the backend/database rules used by V1.

### FR-ITEM-05 — Measurement type

Each item shall have exactly one measurement type.

V1 shall support:

- `MASS`
- `VOLUME`
- `COUNT`

Examples:

- Flour → `MASS`
- Milk → `VOLUME`
- Egg → `COUNT`

### FR-ITEM-06 — Ensure item

When the user adds an item to their pantry by name and that item does not yet exist, the backend shall be able to create the corresponding global `Item` as part of the pantry operation.

If the item already exists, the existing `Item` shall be reused.

### FR-ITEM-07 — Measurement compatibility

An existing item shall not silently change measurement type because a client submits an incompatible unit.

An incompatible item/unit combination shall be rejected.

---

## 4.3 Measurements and Quantities

### FR-MEASURE-01 — Supported measurement categories

V1 shall support mass, volume, and count quantities.

### FR-MEASURE-02 — Canonical storage units

The backend shall store quantities in canonical base units.

The V1 canonical units shall be:

- `MASS` → grams
- `VOLUME` → milliliters
- `COUNT` → pieces

### FR-MEASURE-03 — Supported units

V1 shall support at least the currently defined `MeasurementUnit` values for mass, volume, and count.

The initial set includes:

- gram;
- kilogram;
- milliliter;
- deciliter;
- liter; and
- piece.

### FR-MEASURE-04 — Conversion to base units

Values received from the client shall be converted to canonical base units before being stored or compared.

Examples:

- `1 kg → 1000 g`
- `1.5 L → 1500 ml`
- `7.5 dL → 750 ml`

### FR-MEASURE-05 — Decimal precision

Backend quantity calculations shall use decimal arithmetic rather than binary floating-point arithmetic.

Persisted pantry quantities shall use an appropriate PostgreSQL `NUMERIC` representation.

### FR-MEASURE-06 — Backend-owned conversion

The backend shall own factual conversion rules between measurement units.

The mobile client shall not maintain a duplicate conversion table.

### FR-MEASURE-07 — Display measurement

Where the API returns a presentation-oriented quantity, the backend may convert the canonical quantity to an appropriate display unit using the measurement-display policy.

The client shall render the quantity and unit returned by the backend.

### FR-MEASURE-08 — Numeric JSON representation

Quantities exposed through the API shall be represented as JSON numbers rather than numeric strings.

The API contract shall treat numerically equivalent values such as `2`, `2.0`, and `2.00` as the same quantity.

---

## 4.4 Pantry Management

### FR-PANTRY-01 — One logical pantry per user

Each user shall have one logical pantry in V1.

A separate `Pantry` entity is not required.

The pantry is represented by the set of `PantryItem` records owned by the user.

### FR-PANTRY-02 — View pantry

The system shall allow an authenticated user to view their pantry items.

Each pantry entry returned to the client shall include at least:

- pantry-item identifier;
- item identifier;
- item name;
- quantity; and
- unit.

### FR-PANTRY-03 — Pagination

Pantry listing shall support offset-based pagination.

The API shall support page and size parameters.

The response shall expose a stable public pagination DTO rather than directly exposing Spring Data implementation types.

### FR-PANTRY-04 — User scoping

Pantry queries shall be scoped by the authenticated user's ID.

A user's pantry listing shall never contain another user's pantry entries.

### FR-PANTRY-05 — Create pantry entry from item name

The system shall allow a user to add a pantry item by providing:

- item name;
- quantity; and
- unit.

If the global item already exists, it shall be reused.

If it does not exist, the backend shall create it using the submitted unit's measurement type.

### FR-PANTRY-06 — Set quantity for known item

The system shall allow a user to set the absolute pantry quantity for an already-known global item identified by item ID.

If the user does not yet have a `PantryItem` for that item, the operation shall create one.

If the user already has a `PantryItem` for that item, the operation shall replace its quantity.

Example:

`Milk currently 500 ml; set to 2 L → stored quantity becomes 2000 ml.`

### FR-PANTRY-07 — Relative quantity adjustment

The system shall allow a user to adjust the quantity of an existing pantry item relative to its current quantity.

A positive adjustment shall add stock.

A negative adjustment shall subtract stock.

Example:

`500 ml + 2 dL → 700 ml.`

Example:

`500 ml - 2 dL → 300 ml.`

### FR-PANTRY-08 — Prevent negative stock

A relative adjustment shall not be allowed to make the persisted pantry quantity negative.

### FR-PANTRY-09 — Explicit removal

The system shall allow a user to explicitly remove an item from their pantry.

Deletion shall be safe to repeat if the item is already absent.

### FR-PANTRY-10 — Unique user/item pair

A user shall not have more than one `PantryItem` for the same global `Item`.

The database shall enforce uniqueness of the `(user_id, item_id)` pair.

### FR-PANTRY-11 — Base-unit persistence

The `PantryItem.quantity` value shall be stored in the item's canonical base unit.

The pantry table shall not need a separate persisted unit column for V1.

### FR-PANTRY-12 — Cross-user protection

Set, adjust, and delete operations shall not modify a `PantryItem` owned by another user.

---

## 4.5 Recipe Management

### FR-RECIPE-01 — View recipes

The system shall allow a user to view their saved recipes.

### FR-RECIPE-02 — View recipe details

The system shall allow a user to open a recipe and view:

- recipe name;
- description, if provided;
- number of servings;
- ingredients/items;
- required quantity of each item; and
- the relevant display unit.

### FR-RECIPE-03 — Create recipe

The system shall allow a user to create a recipe.

A recipe shall contain:

- name;
- number of servings; and
- one or more recipe items.

A recipe may contain:

- description.

### FR-RECIPE-04 — Add recipe items

The user shall be able to add multiple items to a recipe.

Each recipe item shall reference a global `Item` and contain a required quantity.

### FR-RECIPE-05 — Canonical recipe quantities

Recipe quantities shall use the same canonical measurement rules as pantry quantities.

### FR-RECIPE-06 — Edit recipe

The system shall allow the owner to modify an existing recipe.

### FR-RECIPE-07 — Delete recipe

The system shall allow the owner to delete a recipe.

Deleting a recipe shall not delete global `Item` records and shall not modify pantry quantities.

### FR-RECIPE-08 — Recipe ownership

Private recipes shall be scoped to their owner.

A user shall not be able to read or modify another user's private recipes.

---

## 4.6 Recipe Availability

### FR-AVAIL-01 — Check availability

The system shall determine whether the user has sufficient pantry stock to cook a recipe.

### FR-AVAIL-02 — Compare normalized quantities

Availability calculations shall compare canonical quantities.

Equivalent units shall therefore be comparable.

Example:

`1 L milk` in the pantry shall satisfy a requirement for `750 ml milk`.

### FR-AVAIL-03 — Identify shortages

If a recipe cannot be cooked, the system shall identify items that are missing or insufficient.

### FR-AVAIL-04 — Missing amount

Where practical, the system shall report the amount missing for each insufficient item.

Example:

Pantry:

- Milk: `300 ml`

Recipe requirement:

- Milk: `500 ml`

Result:

- Missing milk: `200 ml`

---

## 4.7 Cooking Recipes

### FR-COOK-01 — Cook recipe

The system shall allow the user to mark an owned recipe as cooked.

### FR-COOK-02 — Verify all requirements first

Before committing a cook operation, the backend shall verify that all required pantry quantities are available.

### FR-COOK-03 — Deduct ingredients

When cooking succeeds, the required canonical quantity for every recipe item shall be deducted from the user's pantry.

### FR-COOK-04 — Atomic transaction

Cooking a recipe shall be one atomic database transaction.

Either all required pantry deductions succeed or none of them are committed.

### FR-COOK-05 — Insufficient stock

If any required item is missing or insufficient, the cook operation shall fail without partially modifying the pantry.

### FR-COOK-06 — Server-side deduction

The mobile client shall not implement cooking by issuing a sequence of independent pantry-adjustment requests.

The backend shall perform the complete multi-item deduction operation.

---

## 4.8 Shopping List

### FR-SHOP-01 — Select recipes

The system shall allow one or more recipes to be selected for shopping-list generation.

### FR-SHOP-02 — Combine requirements

The backend shall aggregate the required quantity of each shared `Item` across the selected recipes.

### FR-SHOP-03 — Consider pantry contents

The backend shall subtract the user's currently available pantry quantity from the aggregated requirement.

### FR-SHOP-04 — Exclude fully available items

Items already available in sufficient quantity shall not appear on the generated shopping list.

### FR-SHOP-05 — Display generated list

Each generated shopping-list entry shall include at least:

- item;
- quantity required; and
- unit.

### FR-SHOP-06 — Dynamic V1 list

V1 does not require generated shopping lists to be permanently stored.

The list may be calculated dynamically from selected recipes and current pantry state.

---

## 5. Data Requirements

## 5.1 User

A `User` shall contain at least:

- UUID identifier;
- unique email address; and
- password hash.

A user may own:

- multiple `PantryItem` records;
- multiple recipes; and
- multiple refresh-token records over time.

## 5.2 Item

An `Item` shall contain at least:

- numeric identifier;
- unique name; and
- measurement type.

Example:

| ID | Name | Measurement Type |
|---:|---|---|
| 1 | Milk | VOLUME |
| 2 | Flour | MASS |
| 3 | Egg | COUNT |

## 5.3 PantryItem

A `PantryItem` shall contain at least:

- numeric identifier;
- user reference;
- item reference; and
- canonical quantity.

The combination of user and item shall be unique.

The quantity shall be represented using a decimal database type suitable for measured values.

## 5.4 RefreshToken

A refresh-token record shall contain at least:

- UUID identifier;
- user reference;
- token hash;
- expiration timestamp;
- creation timestamp; and
- revocation state/timestamp where applicable.

Raw refresh-token values shall not be required to be stored in the database.

## 5.5 Recipe

A `Recipe` shall contain at least:

- identifier;
- owner reference;
- name;
- optional description; and
- servings.

A recipe shall contain one or more recipe-item entries.

## 5.6 RecipeItem / RecipeIngredient

A recipe-item association shall contain at least:

- identifier;
- recipe reference;
- item reference; and
- required canonical quantity.

The same item should not appear multiple times in the same recipe unless V1 explicitly introduces grouping semantics that require it.

---

## 6. REST API Requirements

The mobile client and backend shall communicate using JSON over a REST-style HTTP API.

## 6.1 Authentication

The authentication API shall support the following operations:

```text
POST /api/auth/register
POST /api/auth/login
POST /api/auth/refresh
POST /api/auth/logout
```

## 6.2 Pantry

The pantry API shall support:

```text
GET    /api/pantry?page={page}&size={size}
POST   /api/pantry/items
PUT    /api/pantry/items/{itemId}
PATCH  /api/pantry/items/{itemId}
DELETE /api/pantry/items/{itemId}
```

### POST `/api/pantry/items`

Purpose:

- add an item when the client identifies it by name rather than an existing item ID;
- reuse an existing global item when possible; and
- create the global item if needed.

The request shall contain at least:

```json
{
  "itemName": "Milk",
  "quantity": 7.5,
  "unit": "DECILITER"
}
```

### PUT `/api/pantry/items/{itemId}`

Purpose:

- set the absolute pantry quantity for an existing global item ID.

The request shall contain at least:

```json
{
  "quantity": 1.5,
  "unit": "LITER"
}
```

### PATCH `/api/pantry/items/{itemId}`

Purpose:

- adjust an existing pantry quantity relative to its current value.

A positive quantity adds stock; a negative quantity removes stock.

Example:

```json
{
  "quantity": -2,
  "unit": "DECILITER"
}
```

### DELETE `/api/pantry/items/{itemId}`

Purpose:

- remove the authenticated user's pantry entry for the given global item.

Deletion shall be idempotent from the client's perspective.

## 6.3 Pantry response

A pantry-item response shall use a flattened representation containing at least:

```json
{
  "pantryItemId": 1,
  "itemId": 10,
  "itemName": "Milk",
  "quantity": 1.5,
  "unit": "LITER"
}
```

## 6.4 Pagination response

Paginated endpoints shall return an application-owned page representation containing at least:

- content;
- page;
- size;
- total elements;
- total pages;
- first-page flag; and
- last-page flag.

## 6.5 Recipes

The recipe API is expected to support at least:

```text
GET    /api/recipes
GET    /api/recipes/{id}
POST   /api/recipes
PUT    /api/recipes/{id}
DELETE /api/recipes/{id}
```

## 6.6 Cooking

The cooking API is expected to support:

```text
POST /api/recipes/{id}/cook
```

## 6.7 Shopping list

The shopping-list API is expected to support an operation equivalent to:

```text
POST /api/shopping-list
```

The final request shape may depend on how selected recipe IDs are represented by the client.

## 6.8 Error responses

Application errors shall be returned using a consistent structured error representation.

An error response shall contain sufficient information for the client to determine:

- HTTP status;
- application error code;
- human-readable message; and
- field information where the error is associated with a specific input field.

---

## 7. Validation Requirements

### VR-01 — Positive create/set quantity

Pantry quantities supplied when creating or absolutely setting pantry stock shall be greater than zero unless the specific endpoint contract explicitly supports zero.

### VR-02 — Signed adjustment quantity

The relative pantry-adjustment operation may accept positive or negative quantities.

A resulting persisted quantity shall never be negative.

### VR-03 — Recipe quantity

Recipe-item quantities shall be greater than zero.

### VR-04 — Recipe contents

A recipe shall contain at least one recipe item before it is considered valid for normal use.

### VR-05 — Recipe name

A recipe name shall not be blank.

### VR-06 — Item name

An item name shall not be blank.

### VR-07 — Unit compatibility

A submitted unit shall be compatible with the item's measurement type.

Examples:

- Flour may use grams or kilograms.
- Milk may use milliliters, deciliters, or liters.
- Eggs may use pieces.

A quantity such as `2 liters of flour` shall be rejected.

### VR-08 — Cross-user access

A request shall not become authorized merely because the client supplies the ID of another user's resource.

### VR-09 — Unknown resources

Operations that require an existing resource shall return an appropriate application error when that resource does not exist or is not visible to the acting user.

---

## 8. Non-Functional Requirements

## 8.1 Usability

### NFR-USAB-01

The application's V1 functionality shall be usable through the React Native graphical client without requiring users to interact directly with the REST API.

### NFR-USAB-02

Common operations such as adding pantry stock, adjusting quantity, and cooking a recipe should require a small number of user interactions.

### NFR-USAB-03

The client shall clearly communicate successful and failed operations.

Examples include:

- item added;
- quantity updated;
- recipe cooked;
- insufficient stock;
- authentication failure; and
- invalid quantity/unit combination.

### NFR-USAB-04

The client layout shall support the mobile screen sizes targeted by the Expo application.

## 8.2 Performance

### NFR-PERF-01

Normal CRUD operations should normally complete within approximately two seconds under expected V1 personal-use load, excluding unusual network conditions.

### NFR-PERF-02

Recipe-availability and shopping-list calculations should appear effectively immediate for normal personal data volumes.

### NFR-PERF-03

Pantry listing shall be paginated so that the public API does not require unbounded result sets.

## 8.3 Reliability

### NFR-REL-01

Application data shall persist across backend restarts.

### NFR-REL-02

Operations involving multiple related database modifications shall use transactions where partial completion could leave inconsistent state.

### NFR-REL-03

A failed cook operation shall leave pantry state unchanged.

### NFR-REL-04

Database uniqueness and foreign-key constraints shall be used where appropriate to protect invariants in addition to service-layer checks.

### NFR-REL-05

Operations that must convert a failed domain result into a transaction failure shall mark the active transaction for rollback before the transactional boundary closes.

## 8.4 Security

### NFR-SEC-01

Passwords shall not be stored in plaintext.

### NFR-SEC-02

Protected API endpoints shall require authenticated access.

### NFR-SEC-03

Authorization shall be enforced by the backend.

Client-side restrictions alone shall not be considered sufficient authorization.

### NFR-SEC-04

A user shall not be able to access another user's pantry or private recipes by manipulating resource IDs or HTTP requests.

### NFR-SEC-05

Application secrets and production database credentials shall not be committed to the repository.

### NFR-SEC-06

JWT verification shall be performed by Spring Security's resource-server support rather than by trusting client-provided identity fields.

### NFR-SEC-07

Persisted refresh-token material shall not expose the original bearer token value if the database is read directly.

## 8.5 Maintainability

### NFR-MAINT-01

The backend shall maintain a clear separation between:

- API/controller concerns;
- domain/business logic;
- persistence; and
- common cross-cutting infrastructure.

### NFR-MAINT-02

Backend code should use feature-oriented packaging so that item, pantry, auth, user, recipe, and future features remain cohesive.

### NFR-MAINT-03

Database schema changes shall be version-controlled with Flyway migrations.

### NFR-MAINT-04

Public API DTOs shall be separated from JPA entities.

### NFR-MAINT-05

The backend shall use explicit result/error types for expected business failures rather than relying only on exceptions for normal control flow.

### NFR-MAINT-06

API behaviour that crosses controller, service, repository, security, and database boundaries shall be covered by automated integration tests.

---

## 9. Technical Constraints

## 9.1 Mobile client

V1 shall use:

- React Native;
- Expo;
- TypeScript; and
- Expo Router or the chosen Expo-compatible routing/navigation solution.

## 9.2 Backend

V1 shall use:

- Java;
- Spring Boot;
- Spring Web;
- Spring Security;
- Spring Security OAuth2 Resource Server for JWT-protected endpoints;
- Spring Data JPA;
- Flyway; and
- Spring Boot Actuator where useful for operational health checks.

## 9.3 Database

V1 shall use PostgreSQL.

The intended identifier strategy is:

- users → UUID;
- refresh tokens → UUID;
- items → numeric identity (`BIGINT`/Java `Long`);
- pantry items → numeric identity (`BIGINT`/Java `Long`); and
- recipe-related identifiers → implementation-defined numeric/UUID strategy consistent with the final model.

## 9.4 Quantity persistence

Pantry quantities shall use a PostgreSQL `NUMERIC` column with sufficient precision for expected personal pantry values.

The current design targets a representation equivalent to `NUMERIC(12,3)`.

## 9.5 Database schema ownership

Flyway migrations shall own schema creation and evolution.

Hibernate schema generation shall not replace migrations.

The application/test configuration should use schema validation to detect mismatches between entities and migrations.

## 9.6 Communication

The client and backend shall communicate via JSON over HTTP.

## 9.7 Repository

The project may remain a monorepo containing at least:

```text
stockit2/
├── stockit-backend/
├── stockit-mobile/
├── docs/
└── README.md
```

---

## 10. Automated Testing Requirements

### TR-01 — API integration tests

Backend integration tests shall exercise the real HTTP layer rather than calling controllers directly.

The expected path is:

```text
RestAssured
→ HTTP endpoint
→ Spring Security
→ Controller
→ Service
→ Repository
→ PostgreSQL test database
```

### TR-02 — PostgreSQL integration environment

Integration tests shall use PostgreSQL through Testcontainers rather than substituting an unrelated in-memory database.

### TR-03 — Schema migrations in tests

Flyway migrations shall run against the integration-test database.

### TR-04 — Test isolation

Integration tests shall start from isolated database state.

The test infrastructure may clear application tables between tests while preserving Flyway schema history.

### TR-05 — Authentication in feature tests

Feature integration tests may generate a valid signed test JWT directly through authentication test infrastructure rather than logging in through the auth endpoint for every test.

Authentication endpoint tests shall separately verify login/register/refresh/logout behaviour.

### TR-06 — Test naming

Integration-test method names shall use the convention:

```text
testOperation__scenario__expectedResult
```

Example:

```text
testSetPantryItem__itemAlreadyInPantry__replacesQuantity
```

### TR-07 — Pantry integration coverage

Pantry API integration tests shall cover at least:

- empty pantry listing;
- listing the authenticated user's items;
- cross-user isolation;
- pagination;
- adding a new global item through the pantry API;
- reusing an existing global item;
- setting an absolute quantity;
- creating a pantry row through the set operation;
- positive quantity adjustment;
- negative quantity adjustment;
- missing pantry item handling;
- deletion;
- idempotent deletion; and
- unauthenticated access.

### TR-08 — Request construction in tests

Integration tests should use request maps, request DTOs, or reusable request helpers rather than hand-written JSON strings when practical.

### TR-09 — Test fixtures

Test fixtures shall support creation of arbitrary valid persisted entities with sensible defaults and allow tests to override only fields relevant to the scenario.

### TR-10 — Business-critical coverage

At minimum, automated tests shall cover:

- authentication;
- pantry isolation and quantity operations;
- measurement conversion;
- recipe availability;
- transactional cooking; and
- shopping-list calculation.

---

## 11. V1 Main User Flows

## UF-01 — Register and authenticate

```text
Open application
    ↓
Register or Log in
    ↓
Backend authenticates user
    ↓
Access + refresh credentials issued
    ↓
Authenticated application session
```

## UF-02 — Add pantry item by name

```text
Open Pantry
    ↓
Choose Add Item
    ↓
Enter item name
    ↓
Enter quantity + unit
    ↓
Backend ensures global Item exists
    ↓
Backend converts quantity to canonical unit
    ↓
PantryItem created or updated
    ↓
Updated pantry displayed
```

## UF-03 — Set pantry quantity for known item

```text
Select known Item
    ↓
Enter desired absolute quantity
    ↓
PUT pantry item
    ↓
Backend validates unit compatibility
    ↓
Backend converts to canonical unit
    ↓
Pantry quantity replaced
```

## UF-04 — Adjust pantry quantity

```text
Select pantry item
    ↓
Choose/add relative amount
    ↓
PATCH pantry item
    ↓
Backend converts adjustment to canonical unit
    ↓
New quantity calculated
    ↓
Negative result?
   ↙       ↘
 Yes       No
  ↓         ↓
Reject     Persist
```

## UF-05 — Create recipe

```text
Open Recipes
    ↓
Create Recipe
    ↓
Enter recipe information
    ↓
Add items
    ↓
Enter required quantities
    ↓
Save
```

## UF-06 — Cook recipe

```text
Open Recipe
    ↓
Select Cook
    ↓
Backend checks all required quantities
    ↓
Enough stock?
   ↙       ↘
 Yes       No
  ↓         ↓
Deduct     Return shortages
all items
  ↓
Commit transaction
  ↓
Success
```

## UF-07 — Generate shopping list

```text
Select recipes
    ↓
Aggregate required item quantities
    ↓
Compare against current pantry
    ↓
Calculate shortages
    ↓
Convert/display useful units
    ↓
Display shopping list
```

---

## 12. Out of Scope for V1

Unless explicitly promoted into V1 later, the following features are out of scope:

- barcode scanning;
- receipt scanning;
- expiration dates;
- expiration notifications;
- nutrition information;
- calorie tracking;
- AI-generated recipes;
- AI ingredient recognition;
- recipe scraping/import from websites;
- meal-planning calendar;
- grocery-store integrations;
- grocery price tracking;
- pantry locations such as fridge/freezer/cupboard;
- recipe sharing between users;
- household/shared pantry support;
- social features;
- moderation/admin tooling for the global item catalogue; and
- a separate web frontend in addition to the Expo mobile client.

The Expo/React Native mobile application itself is in scope for V1.

---

## 13. V1 Definition of Done

StockIt V1 shall be considered complete when:

1. A user can create an account, log in, refresh authentication, and log out.
2. Protected endpoints reject unauthenticated requests.
3. Users cannot access another user's private pantry or recipe data.
4. A user can view a paginated pantry.
5. A user can add a pantry item by name even when the global item does not yet exist.
6. A user can add an already-known global item to their pantry by item ID.
7. A user can set an absolute pantry quantity.
8. A user can increase and decrease pantry stock using compatible units.
9. Pantry quantities cannot become negative.
10. A user can explicitly remove a pantry item.
11. Pantry quantities are persisted in canonical base units in PostgreSQL.
12. The backend correctly converts between supported measurement units.
13. The mobile client renders pantry quantities and units returned by the backend.
14. A user can create, view, edit, and delete recipes.
15. Recipes can contain multiple measured items.
16. StockIt can determine whether a recipe can currently be cooked.
17. StockIt can identify missing or insufficient items.
18. Cooking a recipe deducts all required pantry quantities atomically.
19. Failed cooking operations cannot partially modify pantry contents.
20. A user can generate a shopping list from one or more recipes.
21. Shopping-list calculations account for current pantry stock.
22. Flyway can create the complete V1 schema from an empty PostgreSQL database.
23. Hibernate schema validation succeeds against the migration-created schema.
24. Major API flows are covered by automated tests using the intended PostgreSQL/Testcontainers integration environment.
25. The Expo/React Native client can communicate with the backend and complete the primary V1 user flows.
26. The backend can be run/deployed with persistent PostgreSQL storage and externally supplied secrets/configuration.

At that point, the application can be tagged and released as:

**StockIt v1.0.0**
