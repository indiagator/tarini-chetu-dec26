# Core · Group 5

*AI-written draft, 23 December 2026. **Decided** parts come from `shared-data-model.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.tarini.core` (interface in `com.tarini.core.api`) |
| Frontend folder | `frontend/src/modules/core/` |
| Web addresses | `/api/v1/core/...` |
| Owns these tables | `users`, `companies`, `company_members`, `notifications`, `activity_log` |
| May use | nothing (only `shared`) |
| Used by | everyone |
| Events | none |

**Offers in `api/`**
- `CurrentUser`: who is signed in, their companies and their role in each
- `Companies`: a company by id (name, kind, place)
- `Notifications`: send one to a user (title, body, link)
- `ActivityLog`: record who did what to which record

**Rules it keeps**
- Sign-in: `POST /api/v1/core/login` returns a token
- A call for a company sends `X-Company-Id`; Core checks the person belongs to it
- `VIEWER` reads, `STAFF` also creates and changes, `OWNER` also manages people and accepts or cancels
- `password_hash` never leaves this module, not even in `api/`

**Until the modules it uses are merged,** code against: none (Core comes first; until it is merged, others stand in a fixed sample user and company).

**Sample data it loads:** The three sample companies, their owners and staff, and three workers.

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface:** exact method names and records, merged by **Tue 29 Dec** with a stand-in behind it.
- **Your own tables' extra fields**, beyond the shared ones.
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, not by changing their module.
- **Who in the group builds what.**
