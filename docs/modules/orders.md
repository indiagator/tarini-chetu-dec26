# Orders · Group 4

*AI-written draft, 23 December 2026. **Decided** parts come from `shared-data-model.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.tarini.orders` (interface in `com.tarini.orders.api`) |
| Frontend folder | `frontend/src/modules/orders/` |
| Web addresses | `/api/v1/orders/...` |
| Owns these tables | `enquiries`, `quotes`, `orders`, `order_lines` |
| May use | Core, Catalogue |
| Used by | Documents, Logistics, Billing |
| Events | sends `OrderConfirmed`; hears `InvoicePaid` |

**Offers in `api/`**
- `Orders`: an order by id, with its lines
- `OrderSteps`: mark shipped, mark delivered (for Logistics only)
- Event `OrderConfirmed(orderId)`, which Orders sends
- Event `InvoicePaid(orderId, invoiceId, paidOn)`, declared here and sent by Billing (see `architecture.md`, Events)
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- Only Orders changes an order's status; the steps and who may trigger each are in `shared-data-model.md` section 5
- An order line keeps the product's name and price as they were (snapshot)
- Hearing `InvoicePaid` shows "paid" on the order; it is not a new step

**Until the modules it uses are merged,** code against: Catalogue's `Products` (until it is merged: one sample product).

**Sample data it loads:** The story's enquiry, quote and order (1,250,000 paise).

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface:** exact method names and records, merged by **Tue 29 Dec** with a stand-in behind it.
- **Your own tables' extra fields**, beyond the shared ones.
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, not by changing their module.
- **Who in the group builds what.**
