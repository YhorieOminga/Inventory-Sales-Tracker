SMALL BUSINESS INVENTORY AND SALES TRACKER
Programming 1 - Java Final Project
Ominga, Yhorie L.

DESCRIPTION
A Java Swing desktop application that tracks products, sales, and restocks
for a small business. Data is saved in a local SQLite database.

REQUIREMENTS
- Java JDK 17 or later (developed with JDK 25.0.4)
- Apache NetBeans 31 (optional)
- sqlite-jdbc 3.53.4.0 (included in the lib folder)

HOW TO RUN (NetBeans)
1. Unzip the project.
2. NetBeans: File > Open Project > select the InventorySalesTracker folder.
3. Right-click the project > Clean and Build, then Run.

HOW TO RUN (without NetBeans)
Double-click run.bat in the project folder. (Requires Java installed.)

SAMPLE DATA
inventory.db and the product_images folder contain sample products and sales.
Delete them to start with an empty database; the program recreates them.

NOTE
A Java warning about "restricted methods" may appear in the console.
It comes from the SQLite driver and is not an error.

FOLDERS
src/                 source code (packages: model, dao, database, service, gui, util)
lib/                 SQLite JDBC driver
dist/                runnable JAR
inventory.db         sample database
product_images/      sample product photos