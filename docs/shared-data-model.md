# Shared data model and API rules (draft 4)

*AI-written draft, 23 December 2026, for Prateek to edit. Not agreed yet, except what section 10 marks as decided.*

For the Chetu Fresher DEC26 Smithy: one product, a broader Tarini, built by eight groups. This page fixes only what the groups
share. The picture is in `architecture.md`, and each module's page in `docs/modules/`. Each group designs the inside of its own module in its spec.

## 1. Five ground rules

1. **One owner per table.** Only the owning module reads or writes its tables in code. Everyone else calls that module's Java
   interface (section 7). One database does not mean shared tables.
2. **Point, don't copy.** Store another module's record by its id. The one exception is a snapshot (section 5).
3. **Sample data only.** No real people, companies, payments or documents, and nothing from the live Tarini app.
4. **No AI features in the product.**
5. **This page lives in the repository.** To change it, open a pull request on it, so every group sees it. Code follows only
   after it is merged.

## 2. Conventions for every table

| Thing | Rule |
|---|---|
| Id | `id`, a UUID created by the application |
| Names | Tables plural, `snake_case`; JSON fields `camelCase` |
| Time | `created_at`, `updated_at` in UTC; show Indian time on screen |
| Date only | `YYYY-MM-DD` |
| Money | Whole number of paise in `..._minor`, plus `currency` (`INR`). Never a decimal or float |
| Quantity | Decimal with 3 places, plus `unit`: `KG`, `TONNE`, `LITRE`, `PIECE`, `BAG` |
| Status | Upper-case text from a fixed list, checked on the server |
| Delete | Never removed: set `is_deleted` to true and leave it out of lists |
| Place | `city`, `state`, `country` (two letters, such as `IN`), `pincode` |

## 3. Who owns what

| Group | Module | Tables |
|---|---|---|
| 5 | Platform core | `users`, `companies`, `company_members`, `notifications`, `activity_log` |
| 7 | Food trade catalogue | `products`, `product_photos`, `seller_profiles` |
| 4 | Orders | `enquiries`, `quotes`, `orders`, `order_lines` |
| 1 | Trade facilitation | `document_types`, `trade_documents` |
| 2 | Logistics | `shipments`, `shipment_steps` |
| 3 | Manpower | `jobs`, `worker_profiles` |
| 6 | Machinery | `machines`, `machine_photos`, `machine_bookings` |
| 8 | Payments and invoices | `invoices`, `invoice_lines`, `payments` |
| Integration | Home, menu, dashboard, search | none: reads through the other modules' APIs |

## 4. The shared records

Only the fields other modules may rely on. Section 2's `id`, times and `is_deleted` are on every table. A group may add fields;
it may not rename or remove these.

### Platform core (Group 5)
- **users**: `full_name`, `email` (unique), `password_hash` (never leaves this module), `phone`
- **companies**: `name`, `kind` (`BUYER`, `SELLER`, `BOTH`), `city`, `state`, `country`, `pincode`
- **company_members**: `company_id`, `user_id`, `role` (`OWNER`, `STAFF`, `VIEWER`); one row per person per company
- **notifications**: `user_id`, `title`, `body`, `link`, `read_at`
- **activity_log**: `user_id`, `company_id`, `module`, `action`, `record_type`, `record_id`

### Food trade catalogue (Group 7)
- **products**: `company_id` (the seller), `name`, `category`, `grade`, `unit`, `quantity_available`, `price_minor`, `currency`,
  `status` (`ACTIVE`, `HIDDEN`)
- **seller_profiles**: `company_id` (unique), `about`, `regions_served`

### Orders (Group 4)
- **enquiries**: `product_id`, `buyer_company_id`, `seller_company_id`, `quantity`, `unit`, `message`, `status` (`OPEN`, `QUOTED`, `CLOSED`)
- **quotes**: `enquiry_id`, `unit_price_minor`, `currency`, `valid_until`, `terms`, `status` (`SENT`, `ACCEPTED`, `DECLINED`, `EXPIRED`)
- **orders**: `order_number` (unique), `quote_id`, `buyer_company_id`, `seller_company_id`, `total_minor`, `currency`, `status`
- **order_lines**: `order_id`, `product_id`, `product_name`, `quantity`, `unit`, `unit_price_minor`, `line_total_minor`

### Trade facilitation (Group 1)
- **document_types**: `code` (such as `PACKING_LIST`, `CERTIFICATE_OF_ORIGIN`), `name`, `applies_when`
- **trade_documents**: `order_id`, `document_type_id`, `file_name`, `file_key`, `status` (`MISSING`, `UPLOADED`, `ACCEPTED`, `REJECTED`), `reason`

### Logistics (Group 2)
- **shipments**: `order_id`, pick-up place, delivery place, `pickup_on`, `deliver_by`, `weight_kg`, `status` (`BOOKED`, `PICKED_UP`, `IN_TRANSIT`, `DELIVERED`, `CANCELLED`)
- **shipment_steps**: `shipment_id`, `status`, `place`, `happened_at`, `note`

### Manpower (Group 3)
- **jobs**: `company_id`, `title`, `skill`, `city`, `state`, `starts_on`, `ends_on`, `people_needed`, `pay_minor`, `currency`, `pay_per` (`DAY`, `MONTH`), `status` (`OPEN`, `CLOSED`)
- **worker_profiles**: `user_id` (unique), `skills` (list), `city`, `state`, `available_from`, `available_to`

### Machinery (Group 6)
- **machines**: `company_id` (the owner), `name`, `type`, `condition`, `city`, `state`, `price_per_day_minor`, `currency`, `status` (`ACTIVE`, `HIDDEN`)
- **machine_bookings**: `machine_id`, `renter_company_id`, `starts_on`, `ends_on`, `total_minor`, `currency`, `status` (`REQUESTED`, `ACCEPTED`, `DECLINED`, `CANCELLED`)

### Payments and invoices (Group 8)
- **invoices**: `invoice_number` (unique), `order_id`, `seller_company_id`, `buyer_company_id`, `subtotal_minor`, `tax_minor`, `total_minor`, `currency`, `issued_on`, `due_on`, `status` (`DRAFT`, `ISSUED`), `payment_status` (`UNPAID`, `PART_PAID`, `PAID`)
- **invoice_lines**: `invoice_id`, `description`, `quantity`, `unit`, `unit_price_minor`, `tax_percent`, `line_total_minor`
- **payments**: `invoice_id`, `amount_minor`, `currency`, `paid_on`, `method` (`SAMPLE_BANK`, `SAMPLE_UPI`), `reference`

## 5. Rules that cross modules

**Order steps.** Only Orders changes an order's status.

| From | To | Who triggers it |
|---|---|---|
| (accepted quote) | `PLACED` | Buyer |
| `PLACED` | `CONFIRMED` | Seller |
| `CONFIRMED` | `SHIPPED` | Logistics, when the shipment is `PICKED_UP` |
| `SHIPPED` | `DELIVERED` | Logistics, when the shipment is `DELIVERED` |
| `PLACED`, `CONFIRMED` | `CANCELLED` | Buyer or seller |

- **Snapshots.** An order line keeps the product's name and price as they were when ordered, and an invoice line keeps the order
  line's. A later price change never alters an old order or invoice.
- **Shipments** can be booked only for a `CONFIRMED` order. One order has one shipment that is not cancelled.
- **Documents.** The checklist is created when the order is `CONFIRMED` (Orders announces it with an event, section 7).
- **Invoices** are created from a `CONFIRMED` or later order, and only from orders: machine bookings and jobs are not invoiced.
  An `ISSUED` invoice is never edited. When an invoice becomes `PAID`, Billing sends `InvoicePaid`; Orders shows "paid" on the order,
  which is not a new step.
- **Money sums.** Work out tax per line, round to the nearest paisa (half goes up), then add the lines.
- **Payment status** is worked out from the payments, never typed in. Payments can never add up to more than the total.
- **Bookings.** Two `ACCEPTED` bookings of one machine never overlap. The first and last day both count as booked.

## 6. API rules

- **Address:** `/api/v1/<module>/<records>`. Modules: `core`, `catalogue`, `orders`, `documents`, `logistics`, `manpower`,
  `machinery`, `billing`.
- **Verbs:** `GET` read, `POST` create, `PUT` change, `DELETE` hide. A step such as confirming is a `POST`:
  `/api/v1/orders/orders/{id}/confirm`.
- **Answers:** 200 read or changed, 201 created, 204 nothing to return, 400 bad input, 401 not signed in, 403 not allowed,
  404 not found, 409 clashes with the current state.
- **Errors** always look like this:

```json
{ "error": "ORDER_NOT_CONFIRMED", "message": "Confirm the order before booking a shipment", "timestamp": "2026-12-28T10:00:00Z" }
```

- **Lists** are always paged: `?page=0&size=20`, at most 50.

```json
{ "items": [], "page": 0, "size": 20, "total": 0 }
```

- **Sign-in:** `POST /api/v1/core/login` returns a token. Every other call sends `Authorization: Bearer <token>`.
- **Who is asking:** the token gives the user. A call made for a company also sends `X-Company-Id`, and the server checks the
  person belongs to it. Never trust a user or company id in the body.
- **What a role may do:** `VIEWER` reads, `STAFF` also creates and changes, `OWNER` also manages people and accepts or cancels.
- **Someone else's record** answers 404, not 403, so nobody learns that it exists.

## 7. One codebase, eight modules

**Stack:** Java and Spring Boot for the backend, React for the frontend, one PostgreSQL database, one GitHub repository. The
backend is a *modulith*: one application, split into modules whose borders are checked by a test.

```
backend/src/main/java/com/tarini/
  shared/  core/  catalogue/  orders/  documents/  logistics/  manpower/  machinery/  billing/  integration/
frontend/src/modules/
  core/  catalogue/  orders/  documents/  logistics/  manpower/  machinery/  billing/  integration/
```

**Inside a backend module**
- `api/` holds the interface, records and events other modules may use. Everything else is private to the module.
- A Spring Modulith test fails the build when a module reaches into another module's private code, or when two modules depend on
  each other in a circle.
- The React app talks to the backend only through the web addresses in section 6. Modules talk to each other in Java, not over HTTP.

**Who may call whom**

Every module may also use `shared` (errors, paging, the common columns).

| Module | May use |
|---|---|
| Core | nothing else |
| Catalogue, Manpower, Machinery | Core |
| Orders | Core, Catalogue |
| Documents, Logistics, Billing | Core, Orders |
| Integration | every module |

The starter project already holds this list, and its border test enforces it.

**What each module offers in `api/`**

| Module | Interface | Used by |
|---|---|---|
| Core | who is signed in, their companies and roles; a company by id | everyone |
| Core | send a notification; write to the activity log | everyone |
| Catalogue | a product by id | Orders |
| Orders | an order by id, with its lines | Documents, Logistics, Billing |
| Orders | mark an order shipped; mark it delivered | Logistics |
| Orders | event `OrderConfirmed` with the order id | Documents (creates the checklist) |
| Orders | event `InvoicePaid` (order id, invoice id, date), **declared by Orders, sent by Billing** so that no circle forms | Orders |

Every module except Core also implements two small interfaces from `shared`, which Integration collects:
`SearchProvider` (hits with `type`, `id`, `title`, `subtitle`, `link`) and `SummaryProvider` (up to 3 numbers, each with a `label`,
`value` and `link`).

**Until a module is ready,** the group using it codes against its interface with a stand-in that returns sample data. So the first
code every group merges is its `api/` package, by **Tue 29 December**. Nobody waits.

### Working in one repository
- **`main` always builds and runs.** Nobody pushes to it directly.
- **One branch per member,** named `g<group>/<first-name>`, for example `g4/aakash`.
- **Merge small and often.** Bring `main` into your branch every morning, and open a pull request at least every second day. A
  branch kept apart until 4 January will not join up by the 6th.
- **A pull request needs** a passing build and one approval from another member of the group. A change to another module's folder
  also needs an approval from that group.
- **Stay in your own module's folders.** Shared files (menu, build files, common styles) are changed only by Integration.
- **Database changes** are Flyway files named by date and time, so two people never pick the same number:
  `V20261229_1430__create_products.sql`. A file is never edited once it is in `main`; add a new one.
- **Never commit** passwords, keys or real data.

## 8. Sample data everyone loads

- **Companies:** Green Valley Foods (seller, Nashik), Metro Fresh Traders (buyer, Noida), Bharat Farm Machines (seller, Ludhiana)
- **People:** one `OWNER` and one `STAFF` for each company, and three workers, all with `@example.com` addresses
- **One full story:** Metro Fresh asks Green Valley for 500 KG of onions, gets a quote of 2,500 paise a KG and accepts. The order
  total is 1,250,000 paise (₹12,500). It is confirmed, shipped with its documents, delivered, invoiced and part paid.

This story is also the test on 6 January, when all modules run together.

## 9. Where the work goes

| What | Where |
|---|---|
| Code, tests, database files, this page | The GitHub repository, by pull request |
| Everything else: intent, spec, plan, write-up, demo link | The smithy, on the task it belongs to |
| Task status, comments, questions, group discussion | The smithy |

Members work with the smithy from their own editor, through its MCP server. The steps are in `docs/smithy.md`.

## 10. Decisions

**Decided (Prateek, 23 December 2026)**
- One shared modulith codebase, in Java Spring Boot and React.
- One GitHub repository, `indiagator/tarini-chetu-dec26`, with a branch per member. Public since 23 December, so that `main`
  can be protected: changes reach it only by a reviewed pull request with a passing build.
- Billing invoices orders only; machine bookings and jobs are settled outside the app.
- When an invoice is fully paid, Billing sends `InvoicePaid`, declared in `orders.api`.
- Java 21, Spring Boot 4, React 18 with Vite, PostgreSQL 16.
- Everything that is not code goes to the smithy through its MCP server.

**Still to decide**
1. **Who merges into `main`.** *Suggested: any member once the checks in section 7 pass; Prateek for shared files.*
2. **File storage** for photos and documents. *Suggested: a local folder, with only the `file_key` in the database.*
3. **Tax.** *Suggested: one sample rate per invoice line, with no attempt at real GST rules.*
