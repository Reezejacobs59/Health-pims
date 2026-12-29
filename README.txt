====================================================================
 HEALTHFIRST PHARMACY INVENTORY MANAGEMENT SYSTEM (PIMS)
 Programming 732 Assignment - User Manual
 Student: Baden Jacobs (402313130)
====================================================================

DEFAULT LOGIN CREDENTIALS
--------------------------------------------------------------------
 Administrator :  username = admin      password = admin123
 Cashier       :  username = cashier    password = cash123
(Both accounts are created automatically by database.sql)


WHAT IS IN THIS SUBMISSION
--------------------------------------------------------------------
 /src                        - all Java source files (.java)
 /dist/healthfirst_pims.jar  - a runnable build of the application
 /PIMS/badenjacobs_pims.exe  - the native Windows executable (Launch4j)
 /PIMS/lib/                  - the MySQL Connector/J driver used by the .exe
 /.vscode/settings.json      - VS Code Java project configuration
 database.sql                - creates the database, all 5 tables, and sample data
 README.txt                  - this file
 /screenshots                - required evidence screenshots (see below)
 bill_1.txt, bill_2.txt      - sample bills generated during testing via the
                                Cashier POS "Save Bill" feature (kept as
                                evidence the billing/checkout flow works end
                                to end; safe to ignore or delete)


--------------------------------------------------------------------
HOW TO SET UP THE DATABASE (do this first, regardless of how you run it)
--------------------------------------------------------------------
1. Install MySQL (5.7+/8.0) and make sure the MySQL server is running
   locally on port 3306.

2. Create the database and sample data:
      mysql -u root -p < database.sql
   (or open database.sql in MySQL Workbench and execute it)

3. Confirm the credentials in
      src/com/healthfirst/util/DBConnection.java
   match your own MySQL login. This submission is configured for:
      URL      = jdbc:mysql://localhost:3306/healthfirst_pims
                 ?useSSL=false&allowPublicKeyRetrieval=true
                 &serverTimezone=Africa/Johannesburg
      USER     = root
      PASSWORD = Baden123*
   If you are marking this on a machine with a different MySQL root
   password, change the PASSWORD constant and rebuild (see "Running
   from VS Code" below - editing and re-running only takes a moment).


--------------------------------------------------------------------
OPTION A - RUNNING IT DIRECTLY IN VS CODE (recommended for marking)
--------------------------------------------------------------------
This is the easiest and most reliable way to run the project, and is
how it was built and tested throughout development.

1. Install the "Extension Pack for Java" (Microsoft) in VS Code, if
   not already installed.

2. Open this project's root folder in VS Code (File > Open Folder...
   and select the folder containing /src, /PIMS, /dist, database.sql).
   The included .vscode/settings.json already tells the Java
   extension where the source lives (src/) and where to find the
   MySQL driver (PIMS/lib/*.jar), so no manual classpath setup is
   needed.

3. In the Explorer panel, open:
      src/com/healthfirst/Main.java

4. Click the "Run" link that appears just above the
   public static void main(String[] args) line (or right-click the
   file and choose "Run Java"). VS Code compiles the project and
   launches the application with the MySQL driver already on the
   classpath.

5. The HealthFirst login screen should appear maximised. Log in with
   the credentials above.

If the Integrated Terminal prints "Database connection successful!"
after logging in, the database link is working correctly.


--------------------------------------------------------------------
OPTION B - RUNNING THE PREBUILT .JAR FROM A TERMINAL
--------------------------------------------------------------------
1. Make sure the MySQL Connector/J driver is available. A copy is
   already included at PIMS/lib/mysql-connector-j-26.7.0.jar.

2. From the project root, run:
      java -cp "dist\healthfirst_pims.jar;PIMS\lib\mysql-connector-j-26.7.0.jar" com.healthfirst.Main      (Windows)
      java -cp "dist/healthfirst_pims.jar:PIMS/lib/mysql-connector-j-26.7.0.jar" com.healthfirst.Main      (macOS/Linux)

Double-clicking healthfirst_pims.jar on its own (without -cp) will
NOT find the driver, because the driver lives in a different folder
(PIMS/lib) under a version-specific filename - this is expected and
is why Option A or the .exe below are the recommended ways to run
the finished product.


--------------------------------------------------------------------
OPTION C - RUNNING THE WINDOWS EXECUTABLE (.exe)
--------------------------------------------------------------------
1. Keep the PIMS folder structure exactly as provided:
      PIMS/
        badenjacobs_pims.exe
        lib/
          mysql-connector-j-26.7.0.jar
   The .exe was built with Launch4j and its classpath explicitly
   points at lib\mysql-connector-j-26.7.0.jar relative to itself, so
   the "lib" folder must stay in the same directory as the .exe and
   keep that exact filename.

2. A Java Runtime Environment (JRE/JDK) version 25 or later must be
   installed on the machine running the .exe (Launch4j will show an
   error and prompt for a download if one isn't found).

3. Double-click badenjacobs_pims.exe. The login screen should appear.

The MySQL server + healthfirst_pims database (see the setup section
above) must exist on whichever machine runs the .exe - the .exe does
not bundle a database server, only the application and its JDBC
driver.


====================================================================
 HOW THE SYSTEM WORKS - A WALKTHROUGH FOR THE LECTURER
====================================================================

1. AUTHENTICATION MODULE
--------------------------------------------------------------------
LoginFrame.java collects a username and password and queries the
`users` table via DBConnection. If the credentials match, the
program records the session (see Session.java: user ID, name, role)
and opens one of two dashboards depending on the `role` column:

    role = 'Admin'    -> AdminDashboard.java
    role = 'Cashier'  -> CashierDashboard.java

An incorrect username/password shows an on-screen error and the user
stays on the login screen (no dashboard is opened, no exception is
thrown to the console).


2. CASHIER MODULE (CashierDashboard.java)
--------------------------------------------------------------------
Two tabs are available to a Cashier:

  a) Point of Sale - POSPanel.java
     - Search box filters the `medicines` table by name (medicines
       with 0 stock are excluded from results).
     - Selecting a result and clicking "Add to Cart" adds a CartLine
       (see CartLine.java) to an in-memory list - nothing is written
       to the database yet at this point.
     - The cart table shows running quantities, unit prices and line
       totals, with a live grand total.
     - "Checkout & Generate Bill" runs the whole sale as a single
       JDBC database transaction:
           1. INSERT one row into `sales` (header: date, cashier,
              total)
           2. INSERT one row into `sale_items` per cart line
              (medicine, quantity, price at the time of sale)
           3. UPDATE `medicines.quantity_in_stock` for every item
              sold
       If any step fails (e.g. another sale already used up the last
       units), the whole transaction is rolled back so stock figures
       can never end up inconsistent.
     - On success, BillWindow.java opens showing a formatted receipt,
       which can be saved to a .txt file via "Save Bill" (this is
       what produced bill_1.txt and bill_2.txt in this submission).

  b) Stock Check - StockCheckPanel.java
     - A read-only search screen so a cashier can quote a price or
       check availability without processing a sale. Cashiers cannot
       add, edit or delete medicines from this screen - that
       capability is restricted to the Admin Medicine Management tab.


3. ADMINISTRATOR MODULE (AdminDashboard.java)
--------------------------------------------------------------------
Four tabs, each backed by full JDBC CRUD (Create/Read/Update/Delete)
except Manage Users, which is Create/Read/Delete only (per the
assignment brief's wording: "Create, delete, and manage Cashier
accounts" - no Update requirement was specified):

  a) Manage Medicines - MedicinePanel.java
     Add, edit or remove medicines: name, company, type, price,
     quantity in stock, reorder level, expiry date and linked
     supplier (via a dropdown populated from the `suppliers` table).

  b) Manage Suppliers - SupplierPanel.java
     Full CRUD over supplier contact details (name, contact person,
     phone, email, address).

  c) Manage Users - UserPanel.java
     Create new login accounts (Cashier or Admin), view all existing
     users, and delete accounts that are no longer needed.

  d) Reports - ReportsPanel.java
     Four read-only, tabbed reports, each driven by its own SQL
     query:
       - Sales Report: every completed sale, most recent first
         (joins `sales` to `users` for the cashier's name).
       - Item-Wise Report: units sold and revenue per medicine,
         aggregated from `sale_items` with SUM(), sorted by units
         sold.
       - Low Stock Report: medicines where
         quantity_in_stock <= reorder_level, so re-ordering can be
         planned.
       - Expiry Report: medicines expiring within the next 30 days,
         using
             WHERE expiry_date BETWEEN CURDATE()
                                    AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)
         (deliberately using BETWEEN rather than <= so medicines that
         have already expired in the past are correctly excluded from
         the "expiring soon" list).
     Each tab has its own "Refresh" button to re-run the query after
     new sales/stock changes.


4. THE DATABASE (database.sql)
--------------------------------------------------------------------
Five tables, matching the assignment's required schema:

  users        - login credentials + role (Admin/Cashier)
  suppliers    - medicine supplier contact details
  medicines    - the core inventory table (price, stock, reorder
                 level, expiry date, linked supplier_id FK)
  sales        - one row per completed transaction (header: date,
                 total, which cashier via user_id FK)
  sale_items   - one row per medicine within a sale (normalised line
                 items; price_at_sale is stored separately from
                 medicines.price so historical bills remain accurate
                 even after prices later change)

Foreign keys connect suppliers -> medicines -> sale_items <- sales
<- users, matching the relational structure required by the brief.
Sample data (2 users, 3 suppliers, 8 medicines) is inserted at the
end of the script so the application has data to demonstrate against
immediately after setup.


5. VISUAL DESIGN
--------------------------------------------------------------------
All colours and fonts are centralised in Theme.java: a dark charcoal
background with warm gold accents and cream text, matching the
reference "fine dining" visual style supplied with the assignment
brief, applied consistently across every screen (login, dashboards,
tables, buttons, reports).


====================================================================
 SCREENSHOTS
====================================================================
The /screenshots folder contains clear screenshots of:
   - Login Screen
   - Admin Dashboard (showing the tabs)
   - Manage Medicines tab with data
   - Cashier POS screen with items in a cart
   - A generated Bill window
   - Each of the four reports (Sales, Item-Wise, Low Stock, Expiry)

Suggested file names, for easy cross-referencing:
   01_Login_Screen.png
   02_Admin_Dashboard.png
   03_Manage_Medicines.png
   04_Cashier_POS_Cart.png
   05_Generated_Bill.png
   06_Sales_Report.png
   07_ItemWise_Report.png
   08_LowStock_Report.png
   09_Expiry_Report.png
