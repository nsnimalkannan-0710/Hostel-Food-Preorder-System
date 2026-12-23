# Hostel Food Pre-Order & Waste Reduction System

A Java Swing + MySQL project for reducing hostel mess food waste through
student pre-ordering, with kitchen and admin analytics dashboards.

## Project structure

```
HostelFoodApp/
├── sql/
│   └── schema.sql          -> run this in MySQL first
├── src/
│   ├── Main.java           -> entry point
│   ├── db/
│   │   └── DBConnection.java
│   ├── model/               -> plain entity classes (Student, FoodItem, DailyMenu, OrderHeader, OrderItem, Bill)
│   ├── service/              -> business logic + JDBC/transactions (MenuService, OrderService, KitchenService, BillingService, AnalyticsService)
│   └── ui/                  -> Swing screens (LoginFrame, StudentOrderFrame, KitchenDashboardFrame, AdminDashboardFrame)
└── lib/                     -> put mysql-connector-j-x.x.x.jar here
```

## Setup

### 1. Database
```bash
mysql -u root -p < sql/schema.sql
```
This creates `hostel_food_db` with all 7 tables, the unique constraint enforcing
one order per student per meal, and some seed data (3 students, 9 food items,
1 published dinner menu for today).

### 2. MySQL Connector/J
Download `mysql-connector-j-8.x.x.jar` from https://dev.mysql.com/downloads/connector/j/
and place it in `lib/`.

### 3. Update DB credentials
Edit `src/db/DBConnection.java` and set your actual MySQL password:
```java
private static final String PASSWORD = "your_mysql_password";
```

### 4. Compile
```bash
javac -cp "lib/mysql-connector-j-8.x.x.jar" -d out $(find src -name "*.java")
```

### 5. Run
```bash
java -cp "out:lib/mysql-connector-j-8.x.x.jar" Main
```
(On Windows, use `;` instead of `:` in the classpath.)

## What to demo in the interview

1. **Kitchen dashboard -> Publish menu**: pick items from the 100-item catalog,
   publishes to `DAILY_MENU` + `MENU_ITEM` in one transaction.
2. **Student -> Place order**: shows the transaction with rollback if
   something fails mid-insert, and the `UNIQUE(student_id, menu_id)`
   constraint stopping a double order.
3. **Kitchen dashboard -> Final counts**: the actual "how much to cook" query
   — this is your food-waste-reduction proof.
4. **Admin dashboard**: most-listed vs most-selected foods (menu planning
   insight), and no-show rate (ordered but never collected).

## Notes / things to extend if you have time
- `KitchenService.logCollection()` exists but isn't wired to a UI button yet —
  add a simple "scan/mark collected" screen at the serving counter.
- `BillingService.generateMonthlyBill()` exists but isn't wired to a UI —
  add a button on the admin screen to trigger it per student/month.
- Login is currently role-based only (no real auth) — fine for a demo,
  but mention you'd add password-based login for a production version.
