# Manpower · Group 3

*AI-written draft, 23 December 2026. **Decided** parts come from `shared-data-model.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.tarini.manpower` (interface in `com.tarini.manpower.api`) |
| Frontend folder | `frontend/src/modules/manpower/` |
| Web addresses | `/api/v1/manpower/...` |
| Owns these tables | `jobs`, `worker_profiles` |
| May use | Core |
| Used by | Integration |
| Events | none |

**Offers in `api/`**
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- Jobs show their pay and are not invoiced (decided, 23 December)

**Until the modules it uses are merged,** code against: Core's `CurrentUser` and `Companies`.

**Sample data it loads:** A few jobs from the sample companies, and the three workers' profiles.

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface:** exact method names and records, merged by **Tue 29 Dec** with a stand-in behind it.
- **Your own tables' extra fields**, beyond the shared ones.
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, not by changing their module.
- **Who in the group builds what.**
