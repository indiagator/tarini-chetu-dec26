# Tarini (Chetu DEC26)

One product for the food trade and everything around it: catalogue, orders, documents, logistics, machinery, manpower and
invoices. Eight groups build it together in the Chetu Fresher DEC26 Smithy.

**Sample data only.** No real people, companies, payments or documents. The product has no AI features.

## Run it

You need Java 21, Node 22 or later, and Docker.

```bash
docker compose up -d                          # 1. the database
cd backend && ./mvnw spring-boot:run          # 2. the backend, http://localhost:8090
cd frontend && npm install && npm run dev     # 3. the frontend, http://localhost:5180 (in a second terminal)
```

On Windows, use `mvnw.cmd` in place of `./mvnw`. Open http://localhost:5180 and try the **Example** page.

Run the tests with `./mvnw verify` in `backend`. Docker must be running.

## Read these before you write code

1. [Shared data model and API rules](docs/shared-data-model.md): who owns what, and what the modules agree on
2. [How we work in this repository](CONTRIBUTING.md): branches, pull requests, daily habits
3. [Connect your agent to the smithy](docs/smithy.md): tasks, specs, write-ups and questions

## Where things are

| Folder | Owner |
|---|---|
| `documents` | Group 1 |
| `logistics` | Group 2 |
| `manpower` | Group 3 |
| `orders` | Group 4 |
| `core` | Group 5 |
| `machinery` | Group 6 |
| `catalogue` | Group 7 |
| `billing` | Group 8 |
| `integration`, `shared`, everything outside the modules | Integration |
| `example` | A small finished module to copy from; removed before 6 January |

Each module has a backend folder (`backend/src/main/java/com/tarini/<module>`) and a frontend folder
(`frontend/src/modules/<module>`).
