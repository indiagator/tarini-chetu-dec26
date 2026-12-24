# How we work in this repository

## Code goes here, everything else goes to the smithy

Code, tests and database files come here by pull request. Your intent, spec, plan, write-up, task status and questions go to the
smithy, through your own agent. See [docs/smithy.md](docs/smithy.md).

## Your branch

One branch per member, named `g<group>/<first-name>`:

```bash
git switch main && git pull
git switch -c g4/aakash
git push -u origin g4/aakash
```

**Every morning,** bring in what the others merged:

```bash
git fetch && git merge origin/main
```

**At least every second day,** open a pull request to `main`, even if the feature is not finished. It only has to build and not
break anyone. Keep using the same branch after it is merged. Merge with "Create a merge commit", not "Squash": squashing makes a
long-lived branch clash with itself.

## A pull request needs

- a passing build
- one approval from another member of your group
- an approval from the other group, if you touched their module
- the smithy task it belongs to, in its description

Nobody pushes straight to `main`.

## Building a module

1. Read `example`, in both the backend and the frontend. It is a whole module in miniature.
2. Merge your `api` package first, by **Tuesday 29 December**: the interface and records other groups will use, with a stand-in
   that returns sample answers.
3. Then fill in the real thing behind it, one small pull request at a time.

**Rules the build checks for you:** no reaching into another module's private code, nothing beyond the allowed list in your
module's `package-info.java`, no circles, and tables that match the code.

**Rules you check:** rules live in the service, not the controller; money is a whole number of paise; lists are paged.

## Inside your module

Start flat, as `example` is; split into sub-packages only past about fifteen files.

```
backend/src/main/java/com/tarini/<module>/
  package-info.java          the modules you may use (do not change without Integration)
  api/                       what other modules may use: interfaces, records, events. Nothing else is visible to them
  <Thing>.java               the table's entity
  <Thing>Repository.java     database access
  <Thing>Service.java        the rules; implements your api/ interface
  <Thing>Controller.java     web addresses only: check input, call one service method, return
backend/src/test/java/com/tarini/<module>/   your tests
frontend/src/modules/<module>/
  index.tsx                  your menu entry and first page (exports an AppModule)
  pages/                     one file per page
  components/                pieces used by your pages
  hooks.ts                   fetching and changing data; pages never call the server themselves
  types.ts                   the shapes your web addresses return
```

## Database files

Name them by date and time: `backend/src/main/resources/db/migration/V20261229_1430__create_products.sql`. Never edit one that is
already in `main`; add a new one. Create only your own module's tables.

## Never commit

Passwords, keys (your smithy key included) or real data. If a key slips in, revoke it on the smithy page at once and tell Prateek:
deleting the file does not remove it from the history.
