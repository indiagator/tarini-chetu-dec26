# Machinery · Group 6

*AI-written draft, 23 December 2026. **Decided** parts come from `shared-data-model.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.tarini.machinery` (interface in `com.tarini.machinery.api`) |
| Frontend folder | `frontend/src/modules/machinery/` |
| Web addresses | `/api/v1/machinery/...` |
| Owns these tables | `machines`, `machine_photos`, `machine_bookings` |
| May use | Core |
| Used by | Integration |
| Events | none |

**Offers in `api/`**
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- Two `ACCEPTED` bookings of one machine never overlap; first and last day both count
- Bookings show their total and are not invoiced (decided, 23 December)

**Until the modules it uses are merged,** code against: Core's `CurrentUser` and `Companies`.

**Sample data it loads:** Bharat Farm Machines' machines and one booking.

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface:** exact method names and records, merged by **Tue 29 Dec** with a stand-in behind it.
- **Your own tables' extra fields**, beyond the shared ones.
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, not by changing their module.
- **Who in the group builds what.**
