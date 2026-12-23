# Logistics · Group 2

*AI-written draft, 23 December 2026. **Decided** parts come from `shared-data-model.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.tarini.logistics` (interface in `com.tarini.logistics.api`) |
| Frontend folder | `frontend/src/modules/logistics/` |
| Web addresses | `/api/v1/logistics/...` |
| Owns these tables | `shipments`, `shipment_steps` |
| May use | Core, Orders |
| Used by | Integration |
| Events | none |

**Offers in `api/`**
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- A shipment can be booked only for a `CONFIRMED` order; one order has one shipment that is not cancelled
- On `PICKED_UP` it calls "mark shipped"; on `DELIVERED`, "mark delivered"
- Every status change adds a `shipment_steps` row

**Until the modules it uses are merged,** code against: Orders' `Orders` and `OrderSteps` (until merged: a stand-in that records the calls).

**Sample data it loads:** The story's shipment, Nashik to Noida.

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface:** exact method names and records, merged by **Tue 29 Dec** with a stand-in behind it.
- **Your own tables' extra fields**, beyond the shared ones.
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, not by changing their module.
- **Who in the group builds what.**
