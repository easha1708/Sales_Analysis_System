# Sales Analysis System

Sales Analysis System is a framework-free mini project built with HTML5, CSS3,
Vanilla JavaScript, Core Java, JDBC, and MySQL.

## Project layout

```text
public/
  login.html, dashboard.html, sales-entry.html, search.html, reports.html, settings.html
  css/                 Page styles and shared design system
  js/                  Vanilla JavaScript behaviour
  java/com/sales/      Core Java models, DAOs, JDBC connection and console app
  sql/sales_analysis.sql
```

## Run the application

1. Execute `public/sql/sales_analysis.sql` in MySQL.
2. Update the URL, user, and password constants in
   `public/java/com/sales/db/DBConnection.java`.
3. Download MySQL Connector/J and compile the Java application from the project
   root (replace the JAR path with the downloaded file):

   ```powershell
   javac -cp "C:\path\to\mysql-connector-j-8.x.x.jar" -d public\java\classes (Get-ChildItem public\java -Recurse -Filter *.java).FullName
   java -cp "public\java\classes;C:\path\to\mysql-connector-j-8.x.x.jar" com.sales.app.WebServer
   ```

4. Open `http://localhost:8080/login.html`. The server delivers the same
   existing HTML, CSS, and JavaScript pages; their login and sales data now use
   the Core Java/JDBC/MySQL API. Pass a port number after `WebServer` if 8080
   is unavailable.

5. For the original command-line interface instead, run `com.sales.app.Login`
   using the same classpath.

Default database login: `admin` / `admin123`.
