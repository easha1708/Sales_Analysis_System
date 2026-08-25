Sales Analysis System

Sales Analysis System is a framework-free mini project built with HTML5, CSS3,
Vanilla JavaScript, Core Java, JDBC, and MySQL.

The system provides features for sales entry, searching, analysis, dashboard
monitoring, and report generation based on different sales periods and categories.

## Project layout

```text
public/
  login.html, dashboard.html, sales-entry.html, search.html, reports.html, settings.html
  css/                 Page styles and shared design system
  js/                  Vanilla JavaScript behaviour
  java/com/sales/      Core Java models, DAOs, JDBC connection and web server
  sql/sales_analysis.sql
```

## Run the application

1. Execute `public/sql/sales_analysis.sql` in MySQL.

2. Configure the MySQL database username and password in
   `public/java/com/sales/db/DBConnection.java`.

3. Download MySQL Connector/J and compile the Java application:

   ```powershell
   javac -cp "C:\path\to\mysql-connector-j.jar" -d public\java\classes (Get-ChildItem public\java -Recurse -Filter *.java).FullName
   ```

4. Start the Java web server:

   ```powershell
   java -cp "public\java\classes;C:\path\to\mysql-connector-j.jar" com.sales.app.WebServer
   ```

5. Open the application in your browser:

   `http://localhost:8080/login.html`

The application uses HTML, CSS, and Vanilla JavaScript for the frontend and
Core Java, JDBC, and MySQL for backend processing and data management.

## Features

- Admin login
- Sales entry and management
- Search sales by date and product
- Date-range sales analysis
- Monthly and quarterly analysis
- Yearly sales analysis
- Festival sales analysis
- Dashboard and reports

Default login: `admin` / `admin123`.

## Technology Stack

HTML5 | CSS3 | Vanilla JavaScript | Core Java | JDBC | MySQL

## Author

Easha

B.Tech Computer Science and Engineering
Meerut Institute of Engineering and Technology (MIET)
