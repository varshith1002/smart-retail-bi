# Smart Retail Business Intelligence System

A simple full-stack web app for small/medium retailers to manage products, record sales, track inventory, view analytics, and get ML-based restock suggestions.

**Flow:** Sign up → Add products → Record sales → Analyse → Predict → Restock

## Tech Stack (only these)
- Java, Spring Boot, Spring Data JPA
- React.js, JavaScript, HTML, CSS, Bootstrap
- MySQL
- Weka (ML, in Java)
- Git/GitHub

## Modules
1. **Dashboard** – revenue/sales/products/low-stock cards, monthly revenue chart, recent sales, low-stock alerts
2. **Products** – add/edit/delete, search, category dropdown, stock filters, stock status labels
3. **Sales** – grocery-unit billing, confirm before save, stock validation, auto stock reduce, saved bills, search, item returns and receipt popup
4. **Analytics** – monthly trend, best-selling, slow-moving, last-30-days vs previous-30-days comparison with % badges
5. **Smart Insights** – demand prediction (Weka), current stock vs predicted, suggested restock, model details

## Login (support feature)
- Each account has **private products, sales, dashboard, analytics and insights**.
- Signup collects: name, email, password, phone, shop name, address.
- Profile popup shows: name, phone, shop name, address.
- Passwords are stored as a **PBKDF2 hash**, never plain text.
- Login uses a simple **Spring session** (no Spring Security, no JWT).

## Project Structure
```text
New project/
├── database/
│   ├── schema.sql                  (fresh multi-user grocery-ready tables)
│   ├── update-grocery-billing.sql   (non-destructive upgrade for existing DB)
│   └── sample-data.sql              (empty by design)
├── backend/              (Spring Boot)
└── frontend/             (React)
```

## How to Run (simple)

### 1) Database (MySQL)
**Fresh install:** run `database/schema.sql`.

**Existing database:** run `database/update-grocery-billing.sql` once. It adds grocery units and return tracking with `ALTER TABLE`, so users, products, sales and bills are preserved.

Do **not** run `sample-data.sql` — new users start with an empty workspace. Re-running `schema.sql` drops old tables and clears earlier data.

### 2) Backend (Spring Boot)
1. Open `backend/src/main/resources/application.properties`.
2. Set your MySQL username/password if needed:
   - `spring.datasource.username=root`
   - `spring.datasource.password=root`
3. Run backend:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   Backend runs at: `http://localhost:8080`

### 3) Frontend (React)
On Windows PowerShell, `npm.ps1` may be blocked. Use **Command Prompt (CMD)** instead:

```cmd
cd frontend
npm.cmd install
npm.cmd start
```

Open: `http://localhost:3000`

### 4) First use
1. Click **Create an account** on the login screen.
2. Fill name, email, password, phone, shop name and address.
3. You are signed in automatically to an empty workspace.
4. Add products first, then record sales to see analytics and Smart Insights.

## Grocery units and bills
- Product price is stored per **base unit**: ₹/piece, ₹/kg or ₹/litre.
- Sale lines can be entered as `UNIT`, `kg`, `g`, `L` or `ml`.
- Conversions: `1000 g = 1 kg`, `1000 ml = 1 L`. Quantities use up to 3 decimals; money uses 2 decimals.
- Bills use the sale ID: `BILL-#12`. They are on-screen popups only — no PDF or download.
- The bill header shows shop name, phone and address. Customer name is intentionally skipped.
- Saved bills can be searched by bill number, date or product and reopened with **View Bill**.
- Returns are made from a specific bill line. The exact product is restocked, and the bill shows:
  - original total, returned amount and net total
  - sold qty, returned qty and net qty for each line
- Original sale records are never deleted or overwritten during a return.

## Notes
- The app checks stock before saving a sale. If stock is insufficient, the sale is rejected with a clear message.
- Smart Insights uses Weka Linear Regression on decimal historical monthly sales data and shows model name, history months and average training error.
- Low stock rule (simple): stock <= 5 base units is marked as Low Stock; 0 is Out of Stock.
- Category dropdown is built from your own products. You can also type a new category.
- On Windows PowerShell, `npm.ps1` may be blocked; use `npm.cmd` in Command Prompt as shown above.

## Tests
```bash
cd backend
mvn test
```

```cmd
cd frontend
npm.cmd run build
```
