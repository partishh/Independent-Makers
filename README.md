# Independent Makers Marketplace

Spring Boot REST API for a directory of independent makers (`SellerProfile`) and their catalog listings (`Product`), persisted with Spring Data JPA and PostgreSQL.

## Prerequisites & Database Setup

- Java 17+ (verified with Java 24)
- PostgreSQL running locally on port `5432`

Create the database (or configure overrides via environment variables):

```bash
psql -d postgres -c "CREATE DATABASE independent_makers_marketplace;"
```

`src/main/resources/application.properties` uses:

- `DB_URL` (default: `jdbc:postgresql://localhost:5432/independent_makers_marketplace`)
- `DB_USERNAME` (default: `partish`)
- `DB_PASSWORD` (default: empty)

## Build, Test, and Run

```bash
./mvnw clean test
./mvnw spring-boot:run
```

The server listens on `http://localhost:8080`.

## Architecture & DTO Decisions

- **Base package:** `edu.sst.independentmakersmarketplace` (`IndependentMakersMarketplaceApplication`)
- **Entities (`entity`):**
  - `SellerProfile` (`seller_profiles`): `id` (generated), `shopName`, `email` (unique), `description`, `categories` (`@ElementCollection` in `seller_profile_categories`), `products` (`@OneToMany(mappedBy = "owner")`), `createdAt`, `updatedAt`.
  - `Product` (`products`): `id` (generated), `name`, `description`, `tags` (`@ElementCollection` in `product_tags`), `owner` (`@ManyToOne` referencing `seller_profiles.id`), `createdAt`, `updatedAt`.
- **DTO separation (`dto`):**
  - Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs for both `SellerProfile` and `Product`. Entities stay inside the persistence and service layers.
  - **PUT (`ReplaceRequest`)**: Supplies the full editable state (`shopName`, `email`, `description`, `categories` for profiles; `name`, `description`, `tags`, `sellerId` for products). All required fields and non-null collection lists must be present; generated IDs and `createdAt` are preserved.
  - **PATCH (`PatchRequest`) & explicit `null` handling**:
    - Omitted fields and explicit `null` values in JSON both deserialize to `null` and **preserve the existing stored value** (so patching a single field like `{"description": "..."}` or sending `{"shopName": null}` leaves untouched fields intact rather than clearing required columns).
    - Supplying an empty list (`"categories": []` or `"tags": []`) explicitly clears the tag list.
    - Supplying a non-null blank string (e.g., `{"shopName": "   "}`) or invalid email returns `400 Bad Request`.
  - **Tag normalization:** Trims whitespace and deduplicates tags case-insensitively while preserving order. Blank or `null` tag elements return `400 Bad Request`.
- **HTTP status codes:**
  - `201 Created` on resource creation
  - `200 OK` on reads, lists, searches (returns `[]` when empty), and updates
  - `400 Bad Request` on invalid input (validation failures, blank patch values, blank search tag, non-positive IDs)
  - `404 Not Found` on missing profile, missing listing, unknown `sellerId` on listing writes, or unknown `ownerId` on `/api/listings/by-owner/{ownerId}`
  - `409 Conflict` on duplicate contact email (case-insensitive)

## Endpoints

### Seller Profiles (`/api/profiles`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/profiles` | Create a seller profile (`201`, `400`, `409`) |
| `GET` | `/api/profiles` | List all seller profiles (`200`) |
| `GET` | `/api/profiles/{id}` | Get a seller profile by ID (`200`, `404`) |
| `PUT` | `/api/profiles/{id}` | Full replacement of a seller profile (`200`, `400`, `404`, `409`) |
| `PATCH` | `/api/profiles/{id}` | Partial update of a seller profile (`200`, `400`, `404`, `409`) |
| `GET` | `/api/profiles/search?tag={tag}` | Case-insensitive distinct tag search (`200`, `400`) |

### Product Listings (`/api/listings`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/listings` | Create a product listing for an existing seller (`201`, `400`, `404`) |
| `GET` | `/api/listings` | List all product listings (`200`) |
| `GET` | `/api/listings/{id}` | Get a product listing by ID (`200`, `404`) |
| `PUT` | `/api/listings/{id}` | Full replacement of a product listing (`200`, `400`, `404`) |
| `PATCH` | `/api/listings/{id}` | Partial update of a product listing (`200`, `400`, `404`) |
| `GET` | `/api/listings/search?tag={tag}` | Case-insensitive distinct tag search (`200`, `400`) |
| `GET` | `/api/listings/by-owner/{ownerId}` | List products owned by a seller (`200`, `404` if seller missing) |

## Sample Walkthrough (`curl`)

```bash
# 1. Create Clay Studio
curl -i -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{"shopName":"Clay Studio","email":"clay@example.test","description":"Makes ceramic kitchenware","categories":["ceramics"]}'

# 2. Create Glazed tea mug under profile 1
curl -i -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{"name":"Glazed tea mug","description":"Handmade blue stoneware mug","tags":["drinkware"],"sellerId":1}'

# 3. Case-insensitive tag searches & owner lookup
curl "http://localhost:8080/api/profiles/search?tag=CERAMICS"
curl "http://localhost:8080/api/listings/search?tag=Drinkware"
curl "http://localhost:8080/api/listings/by-owner/1"

# 4. Partial update preserving other fields
curl -X PATCH http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{"description":"Makes wheel-thrown ceramic kitchenware"}'
```

## Verification Summary

- `./mvnw clean test` passes all automated `MockMvc` + Spring Data JPA integration tests against PostgreSQL (`sampleWalkthroughAndFullCrudLifecycle` and `errorCodesEmptySearchesAndDuplicateChecks`), covering `201`/`200`/`400`/`404`/`409`, mixed-case tag search, empty results, single-field `PATCH` + explicit `null` handling, full `PUT` replacement, duplicate email detection, and existing vs unknown owner lookups.
- Live restart persistence verified against PostgreSQL: records created via `POST /api/profiles` and `POST /api/listings` survived stopping and restarting the Spring Boot application JAR and returned identical DTO payloads on `GET`.
- Import [independent-makers-marketplace.postman_collection.json](./independent-makers-marketplace.postman_collection.json) into Postman to run the full request checklist.
