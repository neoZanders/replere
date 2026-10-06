# StockIt V1 Requirements Specification

## Version History
Requirements document version: 1.0

## 1. Purpose

StockIt is a full-stack pantry management web application.

The purpose of the application is to help users keep track of ingredients they currently have at home, manage recipes, determine whether they have enough ingredients to cook a recipe, and identify ingredients that need to be purchased.

StockIt V1 replaces the original desktop Java application with a web-based system using a React frontend, Spring Boot backend, and PostgreSQL database.

---

## 2. V1 Goals

StockIt V1 shall allow a user to:

1. Maintain a digital representation of their pantry.
2. Create and manage recipes.
3. Determine whether a recipe can be cooked using the current pantry contents.
4. Automatically update pantry quantities after cooking a recipe.
5. Generate a shopping list based on selected recipes and current pantry contents.
6. Persist application data in a database.
7. Access their pantry and recipes through a web interface.
8. Keep their data separate from other users' data.

---

## 3. Functional Requirements

### 3.1 User Accounts

#### FR-USER-01 — Register account
The system shall allow a user to create an account.

#### FR-USER-02 — Log in
The system shall allow a registered user to log in.

#### FR-USER-03 — Log out
The system shall allow an authenticated user to log out.

#### FR-USER-04 — User data isolation
The system shall ensure that users can only access and modify pantry items and recipes belonging to their own account.

---

### 3.2 Pantry Management

#### FR-PANTRY-01 — View pantry
The system shall allow the user to view all ingredients currently stored in their pantry.

Each pantry item shall display at least:

- Ingredient name
- Quantity
- Unit

#### FR-PANTRY-02 — Add pantry item
The system shall allow the user to add an ingredient to their pantry.

The user shall provide:

- Ingredient
- Quantity
- Unit

Example:

`Milk — 1500 ml`

#### FR-PANTRY-03 — Increase quantity
The system shall allow the user to increase the quantity of an ingredient already present in their pantry.

Example:

`500 g flour + 1000 g flour → 1500 g flour`

#### FR-PANTRY-04 — Decrease quantity
The system shall allow the user to decrease the quantity of an ingredient in their pantry.

The system shall not allow the pantry quantity to become negative.

#### FR-PANTRY-05 — Remove pantry item
The system shall allow the user to completely remove an ingredient from their pantry.

#### FR-PANTRY-06 — Zero quantity handling
When the quantity of a pantry item reaches zero, the system shall remove the item from the active pantry.

---

### 3.3 Ingredient Management

#### FR-ING-01 — Ingredient identity
Ingredients shall be represented as separate entities rather than identified only by free-text names.

For example, `Milk` shall refer to the same ingredient when used by both recipes and pantry items.

#### FR-ING-02 — Ingredient measurement type
Each ingredient shall have a measurement type.

V1 shall support:

- `MASS`
- `VOLUME`
- `COUNT`

Examples:

- Flour → `MASS`
- Milk → `VOLUME`
- Egg → `COUNT`

#### FR-ING-03 — Canonical units
The backend shall store ingredient quantities using canonical units.

V1 canonical units shall be:

- `MASS` → grams
- `VOLUME` → milliliters
- `COUNT` → pieces

#### FR-ING-04 — Unit conversion
The system shall convert supported units into their canonical representation before storing or comparing quantities.

Examples:

- `1 kg → 1000 g`
- `1.5 L → 1500 ml`

---

### 3.4 Recipe Management

#### FR-RECIPE-01 — View recipes
The system shall allow the user to view their saved recipes.

#### FR-RECIPE-02 — View recipe details
The system shall allow the user to open a recipe and view:

- Recipe name
- Description, if provided
- Number of servings
- Ingredients
- Required quantity of each ingredient

#### FR-RECIPE-03 — Create recipe
The system shall allow the user to create a recipe.

A recipe shall contain:

- Name
- Number of servings
- One or more ingredients

A recipe may contain:

- Description

#### FR-RECIPE-04 — Add recipe ingredients
The user shall be able to add multiple ingredients to a recipe.

Each recipe ingredient shall contain:

- Ingredient
- Required quantity

#### FR-RECIPE-05 — Edit recipe
The system shall allow the user to modify an existing recipe.

#### FR-RECIPE-06 — Delete recipe
The system shall allow the user to delete a recipe.

Deleting a recipe shall not delete its ingredients from the ingredient database or pantry.

---

### 3.5 Recipe Availability

#### FR-AVAIL-01 — Check recipe availability
The system shall determine whether the user currently has enough ingredients to cook a recipe.

#### FR-AVAIL-02 — Identify missing ingredients
If a recipe cannot be cooked, the system shall identify which ingredients are missing or insufficient.

Example:

Pantry:

- Flour: 500 g
- Milk: 300 ml

Recipe requires:

- Flour: 400 g
- Milk: 500 ml

Result:

`Missing: 200 ml milk`

#### FR-AVAIL-03 — Compare normalized quantities
Recipe availability calculations shall compare quantities using canonical units.

---

### 3.6 Cooking Recipes

#### FR-COOK-01 — Cook recipe
The system shall allow the user to mark a recipe as cooked.

#### FR-COOK-02 — Verify inventory
Before cooking a recipe, the backend shall verify that sufficient quantities of all required ingredients exist in the user's pantry.

#### FR-COOK-03 — Deduct ingredients
When a recipe is successfully cooked, the required ingredient quantities shall automatically be deducted from the pantry.

Example:

Pantry before:

`Flour: 1000 g`

Recipe:

`Flour: 300 g`

Pantry after:

`Flour: 700 g`

#### FR-COOK-04 — Atomic operation
Cooking a recipe shall be performed as one atomic operation.

If any required ingredient cannot be deducted, no pantry quantities shall be modified.

#### FR-COOK-05 — Insufficient stock
The system shall prevent a recipe from being cooked if there are insufficient ingredients.

The user shall be informed which ingredients are missing.

---

### 3.7 Shopping List

#### FR-SHOP-01 — Select recipes
The system shall allow the user to select one or more recipes for shopping-list generation.

#### FR-SHOP-02 — Combine ingredient requirements
When multiple recipes are selected, the system shall calculate the combined amount required for each ingredient.

Example:

Recipe A:

`Milk: 300 ml`

Recipe B:

`Milk: 500 ml`

Total requirement:

`Milk: 800 ml`

#### FR-SHOP-03 — Consider pantry contents
The system shall subtract quantities already available in the pantry from the total amount required.

Example:

Required:

`Milk: 800 ml`

Pantry:

`Milk: 300 ml`

Shopping list:

`Milk: 500 ml`

#### FR-SHOP-04 — Exclude available ingredients
Ingredients for which the pantry already contains a sufficient quantity shall not appear on the shopping list.

#### FR-SHOP-05 — Display generated list
The generated shopping list shall display:

- Ingredient
- Quantity required
- Unit

#### FR-SHOP-06 — Dynamic shopping list
V1 does not require generated shopping lists to be permanently stored.

The shopping list may be calculated dynamically from the selected recipes and current pantry state.

---

## 4. Data Requirements

### 4.1 User

A User shall contain at least:

- ID
- Account credentials
- Creation timestamp

A User may own:

- Multiple PantryItems
- Multiple Recipes

### 4.2 Ingredient

An Ingredient shall contain:

- ID
- Name
- Measurement type

Example:

| ID | Name | Measurement Type |
|---|---|---|
| 1 | Milk | VOLUME |
| 2 | Flour | MASS |
| 3 | Egg | COUNT |

### 4.3 PantryItem

A PantryItem shall contain:

- ID
- User
- Ingredient
- Quantity

A user shall not have multiple active PantryItems referring to the same ingredient.

### 4.4 Recipe

A Recipe shall contain:

- ID
- Owner
- Name
- Description
- Servings

A Recipe shall contain one or more RecipeIngredients.

### 4.5 RecipeIngredient

A RecipeIngredient shall contain:

- ID
- Recipe
- Ingredient
- Required quantity

The combination of Recipe and Ingredient should be unique.

---

## 5. Validation Requirements

### VR-01
Ingredient quantities shall be greater than zero when adding stock.

### VR-02
Recipe ingredient quantities shall be greater than zero.

### VR-03
A recipe shall contain at least one ingredient.

### VR-04
A recipe name shall not be empty.

### VR-05
An ingredient name shall not be empty.

### VR-06
Pantry quantities shall never become negative.

### VR-07
Quantities shall use a unit compatible with the ingredient's measurement type.

Examples:

- Flour may use `g` or `kg`.
- Milk may use `ml` or `L`.
- Egg may use pieces.

A quantity such as `2 liters of flour` shall be rejected.

---

## 6. Non-Functional Requirements

### 6.1 Usability

#### NFR-USAB-01
The application's main functionality shall be accessible through a graphical web interface without requiring users to interact directly with the REST API.

#### NFR-USAB-02
Common operations such as adding a pantry item or cooking a recipe should require only a small number of user interactions.

#### NFR-USAB-03
The interface shall clearly communicate successful and failed operations.

Examples include:

- Ingredient successfully added
- Recipe successfully cooked
- Insufficient ingredients
- Invalid quantity

#### NFR-USAB-04
The interface shall support desktop and mobile screen sizes.

### 6.2 Performance

#### NFR-PERF-01
Normal CRUD operations should return within approximately 2 seconds under normal V1 usage.

#### NFR-PERF-02
Shopping-list and recipe-availability calculations should appear effectively immediate to the user for normal personal usage.

### 6.3 Reliability

#### NFR-REL-01
Application data shall persist across server restarts.

#### NFR-REL-02
Database operations involving multiple related modifications shall use transactions where partial updates could otherwise leave the system in an inconsistent state.

#### NFR-REL-03
A failed cook operation shall leave pantry data unchanged.

### 6.4 Security

#### NFR-SEC-01
Passwords shall not be stored in plaintext.

#### NFR-SEC-02
Protected API endpoints shall require authentication.

#### NFR-SEC-03
Authorization shall be enforced by the backend.

Frontend restrictions alone shall not be considered sufficient authorization.

#### NFR-SEC-04
A user shall not be able to access another user's pantry or private recipes by manually modifying API requests or resource IDs.

#### NFR-SEC-05
Application secrets and database credentials shall be provided through environment variables or another secure configuration mechanism and shall not be committed to the source repository.

### 6.5 Maintainability

#### NFR-MAINT-01
The Spring Boot backend shall separate:

- HTTP/controller logic
- Business logic
- Persistence logic

#### NFR-MAINT-02
Database schema changes shall be version controlled using migrations.

#### NFR-MAINT-03
Business-critical functionality shall have automated tests.

This includes at minimum:

- Shopping-list calculation
- Recipe availability calculation
- Cooking/deducting ingredients
- Quantity conversions

---

## 7. Technical Constraints

StockIt V1 shall use the following architecture.

### Frontend

- React
- TypeScript

### Backend

- Java
- Spring Boot
- Spring Web
- Spring Data JPA

### Database

- PostgreSQL

### Communication

The frontend and backend shall communicate using a REST API with JSON representations.

### Persistence

Application state shall be stored in PostgreSQL rather than local serialized Java objects.

---

## 8. Initial REST API

The initial API should support approximately the following operations.

### Pantry

```text
GET    /api/pantry
POST   /api/pantry
PATCH  /api/pantry/{id}
DELETE /api/pantry/{id}
```

### Ingredients

```text
GET    /api/ingredients
GET    /api/ingredients?search={query}
POST   /api/ingredients
```

### Recipes

```text
GET    /api/recipes
GET    /api/recipes/{id}
POST   /api/recipes
PUT    /api/recipes/{id}
DELETE /api/recipes/{id}
```

### Cooking

```text
POST /api/recipes/{id}/cook
```

### Shopping List

```text
POST /api/shopping-list
```

Authentication endpoints depend on the authentication solution selected during implementation.

---

## 9. V1 Main User Flows

### UF-01 — Add groceries

```text
Open Pantry
    ↓
Add ingredient
    ↓
Select ingredient
    ↓
Enter quantity
    ↓
Save
    ↓
Pantry updated
```

### UF-02 — Create recipe

```text
Open Recipes
    ↓
Create Recipe
    ↓
Enter recipe information
    ↓
Add ingredients
    ↓
Enter required quantities
    ↓
Save
```

### UF-03 — Cook recipe

```text
Open Recipe
    ↓
Select "Cook"
    ↓
Backend verifies ingredients
    ↓
Enough ingredients?
     ↙           ↘
   Yes            No
    ↓              ↓
Deduct stock    Show missing
    ↓           ingredients
Success
```

### UF-04 — Generate shopping list

```text
Select recipes
    ↓
Calculate total ingredient requirements
    ↓
Compare against pantry
    ↓
Calculate missing quantities
    ↓
Display shopping list
```

---

## 10. Out of Scope for V1

The following features are explicitly excluded from V1:

- Barcode scanning
- Receipt scanning
- Expiration dates
- Expiration notifications
- Nutrition information
- Calorie tracking
- AI-generated recipes
- AI ingredient recognition
- Recipe scraping/importing from websites
- Meal-planning calendar
- Grocery-store integrations
- Grocery price tracking
- Pantry locations such as fridge/freezer/cupboard
- Recipe sharing between users
- Household/shared pantry support
- Social features
- Native mobile applications

These may be considered for later versions.

---

## 11. V1 Definition of Done

StockIt V1 shall be considered complete when:

1. A user can create an account and log in.
2. A user can add, modify, view, and remove pantry ingredients.
3. Pantry data persists in PostgreSQL.
4. A user can create, edit, view, and delete recipes.
5. Recipes can contain multiple measured ingredients.
6. StockIt can determine whether a recipe can currently be cooked.
7. StockIt can identify missing ingredients.
8. Cooking a recipe correctly deducts its ingredients from the pantry.
9. Failed cooking operations cannot partially modify pantry contents.
10. A user can generate a shopping list from one or more recipes.
11. Shopping-list calculations account for ingredients already available.
12. Users cannot access each other's private data.
13. Major business logic has automated tests.
14. The frontend and backend are deployed.
15. The production application uses a persistent PostgreSQL database.
16. The application can be used successfully from its public web URL.

At that point, the application can be tagged and released as:

**StockIt v1.0.0**
