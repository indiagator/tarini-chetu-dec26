# Documents (trade facilitation) · Group 1

*AI-written draft, 23 December 2026. **Decided** parts come from `shared-data-model.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.tarini.documents` (interface in `com.tarini.documents.api`) |
| Frontend folder | `frontend/src/modules/documents/` |
| Web addresses | `/api/v1/documents/...` |
| Owns these tables | `document_types`, `trade_documents` |
| May use | Core, Orders |
| Used by | Integration |
| Events | hears `OrderConfirmed` |

**Offers in `api/`**
- `SearchProvider`, `SummaryProvider`
- Anything else only if another group asks for it in its spec

**Rules it keeps**
- The checklist is created when Orders sends `OrderConfirmed`
- Statuses `MISSING`, `UPLOADED`, `ACCEPTED`, `REJECTED`; a rejection carries a reason
- Files: see the open decision on file storage (`shared-data-model.md` section 10)

**Until the modules it uses are merged,** code against: Orders' `Orders` and the `OrderConfirmed` event (until merged: one sample confirmed order).

**Sample data it loads:** Document types such as packing list and certificate of origin.

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface:** exact method names and records, merged by **Tue 29 Dec** with a stand-in behind it.
- **Your own tables' extra fields**, beyond the shared ones.
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, not by changing their module.
- **Who in the group builds what.**
