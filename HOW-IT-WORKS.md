# How eLeaseTrack works

A beginner's guide to the code. Read it top to bottom once; after that, use it as a map.

## 1. The big picture

eLeaseTrack is two programs that talk to each other:

```
 Browser (React, port 5173)  ──/api/...──▶  Backend (Spring Boot, port 8080)  ──▶  MySQL database
        frontend/                                  backend/                       "eleasetrack"
```

- The **frontend** draws the screens. When it needs data it calls a URL that starts with
  `/api`, for example `GET /api/tenants`.
- Vite (the tool that runs the frontend) passes every `/api` request on to the backend
  (see `frontend/vite.config.js`). That's why the frontend never writes `localhost:8080`.
- The **backend** reads and writes the database and sends the answer back as JSON.

There are two kinds of users in the same app:

| Who | What they do | Their pages start with |
|---|---|---|
| Landlord (role `ADMIN`) | properties, tenants, approve payments, utility reminders | `/admin/...` |
| Tenant (role `TENANT`) | see what they owe, send a rent payment, confirm utility bills | `/me...` |

## 2. The backend: three layers

Every request goes through three layers, always in the same order:

```
Controller  ──▶  Service  ──▶  Repository  ──▶  database
(the URL)        (the rules)    (save / find)
```

| Folder | What's in it | Example |
|---|---|---|
| `controller/` | Maps a URL to a Java method. No rules here, it just calls one service method. | `TenantController.getTenants()` answers `GET /api/tenants` |
| `service/` | The rules of the app ("a GCash payment needs a screenshot"). | `PaymentService.addPayment()` |
| `repository/` | Talks to one table. Spring writes the SQL for us from the method name. | `findByTenantIdAndStatus(...)` |
| `entity/` | One class per table. Each public field is a column. | `Tenant` → table `tenant` |

Some words you'll see:

- `@Entity` — "this class is a database table". Hibernate creates the table for us
  (`spring.jpa.hibernate.ddl-auto=update` in `application.properties`).
- `@Transient` — "this field is NOT a column". The service fills it in before sending the
  object to the browser. Example: `Tenant.rent` (Paid / Due soon / Overdue) is worked out
  fresh every time and never saved.
- `@RestController`, `@GetMapping`, `@PostMapping`, `@PutMapping` — "this method answers
  this URL". `@PathVariable` reads the `{id}` part, `@RequestBody` reads the JSON body.
- `ResponseStatusException` — how a service says "no" (e.g. 401 wrong password, 409 already
  decided). Spring turns it into JSON with a `detail` message that the frontend shows.
- The admin login `admin` / `admin123` is built into `LoginService`, so it always works,
  even on an empty database. Everything else is added through the app.

### The tables

| Table | One row is... | Feature |
|---|---|---|
| `users` | a login (admin or tenant) | — |
| `property` | one rentable space (A1, C1...) | 1 |
| `tenant` | a person | 1 |
| `contract` | a tenant renting a property: rent, move-in date, due day, advance | 1 |
| `billing` | one month's rent bill for a contract | 2 |
| `payment` | money a tenant says they sent for one bill | 2 |
| `utility_account` | one meter (water or electric) of a property | 3 |
| `utility_period` | one month's utility bill for a meter: confirmed or not | 3 |

## 3. The important rules

1. **Rent status is calculated, never saved.** Only `RentStatusService.summarize` decides
   Paid / Due soon / Overdue, so every screen shows the same answer.
   - **PAID** — every bill so far is fully paid.
   - **OVERDUE** — *any* bill is unpaid and its due date has passed.
   - **DUE_SOON** — something is unpaid, but nothing is late yet.
2. **Bills make themselves.** Nobody presses "create bills". Whenever a contract's bills are
   read, `BillingService.createMissingBills` adds any missing month from move-in up to this
   month. Running it twice changes nothing. The due day is the move-in day (moved in on the
   5th → due every 5th; in short months it uses the last day). The advance pays for the
   first whole months (`coveredByAdvance`). A bill can be paid in several parts.
3. **A payment is decided once.** It starts `PENDING`; the landlord approves or rejects it.
   Deciding again gives an error (409). Only `APPROVED` payments count toward a bill.
4. **A payment must be more than ₱0. GCash and bank payments need a reference number and a screenshot.** Cash needs neither.
5. **Utilities never touch rent.** The tenant pays MCWD / Visayan Electric directly. The app
   only tracks "confirmed" or "not confirmed" and how many days late. Confirming a utility
   bill never creates a payment.
6. **Moving out deletes the tenant completely** (`TenantService.moveOut`): the property
   becomes `VACANT` again, and the tenant, their contract, login, rent bills, payments and
   utility bills are all deleted. Each feature deletes its own tables:
   `BillingService.deleteBillsAndPayments` (Feature 2) and
   `UtilityService.deleteUtilityBills` (Feature 3).

## 4. The frontend

```
frontend/src/
  main.jsx        starts React and the router
  App.jsx         who is logged in + which page belongs to which URL
  lib/api.js      getData(url) and sendData(method, url, data): all backend calls
  lib/format.js   peso(), dates, labels
  components/     small pieces used by many pages (header, list row, status pill...)
  pages/          one file per screen
  styles/global.css  every style in the app
```

### Who is logged in

`App.jsx` keeps one piece of state: `user`.

- `null` → show `LoginPage`.
- `{ role: 'ADMIN', ... }` → the landlord's routes.
- `{ role: 'TENANT', tenantId: 3, ... }` → the tenant's routes. `tenantId` is passed down
  as a prop so tenant pages ask only for *their* data.

`user` is also saved in `localStorage`, so a page refresh doesn't log you out.

### How every page loads data

All pages follow the same pattern. Once you understand one, you understand them all:

```jsx
const [payments, setPayments] = useState(null)   // null = still loading

async function loadPayments() {
  try {
    const list = await getData('/api/payments')  // ask the backend
    setPayments(list)                            // React redraws the page
  } catch (err) {
    alert(err.message)                           // the backend's "detail" message
  }
}

useEffect(() => {
  loadPayments()        // run once, when the page first appears
}, [])
```

After saving something (approve, add, confirm...), the page calls `loadX()` again so it
always shows what the database really has.

### The screens

| URL | Page | Who |
|---|---|---|
| `/admin/tenants` | TenantsPage — list, search, filter chips | landlord |
| `/admin/tenants/new` | AddTenantPage — property, contract and login in one form | landlord |
| `/admin/tenants/:id` | TenantDetailPage — contract, bills, payments, Move out | landlord |
| `/admin/properties` | PropertiesPage — all properties + add a property | landlord |
| `/admin/payments` | PaymentsPage — all payments with filter chips | landlord |
| `/admin/payments/:id` | PaymentApprovalPage — screenshot + Approve / Reject | landlord |
| `/admin/utilities` | UtilityBoardPage — who hasn't confirmed, Copy reminder | landlord |
| `/me` | TenantHomePage — what I owe | tenant |
| `/me/pay` | SendPaymentPage — pay one unpaid bill | tenant |
| `/me/bills` | MyBillsPage — confirm I paid water / electricity | tenant |

## 5. Following one request from start to finish

Example: a tenant sends a GCash payment.

1. `SendPaymentPage.jsx` — the tenant picks a bill, types the amount and reference number,
   and attaches a screenshot (turned into text, a "data URL", max 2 MB).
2. It calls `sendData('POST', '/api/payments', {...})` from `lib/api.js`.
3. Vite passes the request to the backend.
4. `PaymentController` receives it and calls `PaymentService.addPayment(payment)`.
5. `PaymentService` checks the rule (GCash → reference + screenshot required), sets the
   status to `PENDING`, and saves it with `PaymentRepository`.
6. The saved payment goes back as JSON. The landlord now sees it on `/admin/payments`.
7. When the landlord taps **Approve**, `PaymentService.decide` sets it to `APPROVED`. The
   next time the bills are read, `BillingService` counts it and `RentStatusService` may now
   say **PAID**.

## 6. Running the app

You need: **JDK 21**, **Node.js**, and **MySQL 8** (or Docker, or nothing at all with H2).

### Database

Pick one:

- **MySQL installed on your PC.** User `root`, password `root` by default. If your password
  is different, create `backend/src/main/resources/application-local.properties` with
  `spring.datasource.password=yourpassword` (that file is not uploaded to GitHub).
- **Docker.** From the project folder: `docker compose up -d`.
- **No database at all (H2).** In `application.properties`, put `#` in front of the three
  MySQL `spring.datasource` lines and remove the `#` from the three H2 lines. Data is then
  lost every time the backend restarts.

The `eleasetrack` database is created automatically.

### Backend (terminal 1)

```
cd backend
mvnw.cmd spring-boot:run        # PowerShell
./mvnw spring-boot:run          # Git Bash
```

It runs on http://localhost:8080.

### Frontend (terminal 2)

```
cd frontend
npm install                     # only the first time
npm run dev
```

Open http://localhost:5173.

### Logging in

- Landlord: `admin` / `admin123` (built into the app, always works).
- The database starts empty. Add properties first, then add tenants. Each tenant gets the
  username and password you type in the Add tenant form.
- Every new property gets one water meter (MCWD, due the 15th) and one electric meter
  (Visayan Electric, due the 20th).

### Starting over

When a table changes, the easiest fix is to delete the database and start again: drop the
`eleasetrack` database in MySQL and restart the backend. It recreates the tables and the
admin login.

### On the Android emulator

```
cd frontend
npm run dev:android
adb reverse tcp:5173 tcp:5173
```

Then open http://localhost:5173 in the emulator's Chrome.
