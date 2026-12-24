# Integration

*AI-written draft, 23 December 2026.*

## Decided

| | |
|---|---|
| Backend package | `com.tarini.integration` (no `api/`: nobody uses Integration) |
| Frontend folder | `frontend/src/modules/integration/`, plus the shared files: `App.tsx`, `shared/`, `styles.css` |
| Owns these tables | none |
| May use | every module |
| Owns these files | the menu, build files (`pom.xml`, `package.json`, the workflow), common styles |

**Does**
- The home page, the menu, the dashboard (every module's `SummaryProvider`) and search (every module's `SearchProvider`).
- Keeps `main` building, reviews changes to shared files, and runs the 6 January test: the sample story end to end.
- Decides new events and new arrows in `architecture.md`, with the groups concerned.

**People:** whoever is on an Integration task in the smithy, and Prateek.
