# Catalogue · Group 7

*AI-written draft, 23 December 2026. **Decided** parts come from `shared-data-model.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.tarini.catalogue` (interface in `com.tarini.catalogue.api`) |
| Frontend folder | `frontend/src/modules/catalogue/` |
| Web addresses | `/api/v1/catalogue/...` |
| Owns these tables | `products`, `product_photos`, `seller_profiles` |
| May use | Core |
| Used by | Orders |
| Events | none |

**Offers in `api/`**
- `Products`: a product by id, with seller company, name, unit, price, currency, status, quantity available
- `SearchProvider`, `SummaryProvider` for Integration

**Rules it keeps**
- Only a seller company's `OWNER` or `STAFF` changes its products
- A `HIDDEN` product is not offered, but old orders still show it by their snapshot

**Until the modules it uses are merged,** code against: Core's `CurrentUser` and `Companies`.

**Sample data it loads:** Green Valley's onions at 2,500 paise a KG, and a few more products.

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface:** exact method names and records, merged by **Tue 29 Dec** with a stand-in behind it.
- **Your own tables' extra fields**, beyond the shared ones.
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, not by changing their module.
- **Who in the group builds what.**
