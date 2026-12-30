# GlowCart – Online Cosmetics Store

An MCA Semester 1 project: a cosmetics shopping website with a customer store and an admin area.

**Built with:** Java 17, Servlets, JSP, JSTL and EL, HTML, CSS, JDBC, MySQL 8, Apache Tomcat 9, Maven.
There is no JavaScript and no framework.

## Quick start

1. Run `database/glowcart.sql` in MySQL (skip this if you already have the GlowCart database).
2. Put your MySQL user name and password in `src/main/resources/db.properties`.
3. Run `mvn clean package`, copy `target/GlowCart.war` to Tomcat 9's `webapps` folder and start Tomcat. Or use the Eclipse or VS Code steps below.
4. Open <http://localhost:8080/GlowCart/>

### Updating from the earlier version

This version changes only the design. The tables, URLs and logins are the same, so **you do not need to run the SQL script again** and your data stays.
Replace the old project folder with this one, enter your MySQL password in `db.properties` again, and build. If the old pictures or colours still appear, delete the `GlowCart` folder inside Tomcat's `webapps` and press Ctrl+F5 in the browser.

## 1. Install these first

| Software | Version | Check |
|---|---|---|
| JDK | 17 | `java -version` |
| Maven | 3.6 or newer (Eclipse has its own) | `mvn -version` |
| MySQL Server | 8.0.16 or newer | `mysql --version` |
| Apache Tomcat | **9.0.x** – the ZIP from tomcat.apache.org | the folder name |

**Do not use Tomcat 10 or 11.** They need `jakarta.servlet`, but this project uses `javax.servlet`.

The first build needs the internet, because Maven downloads the libraries. After that it works offline.

## 2. Create the database

`database/glowcart.sql` creates the database, all nine tables and the sample data.

> The script **deletes and re-creates** any database named `glowcart`. Run it again whenever you want the original data back.

- **MySQL Workbench:** File > Open SQL Script > choose `glowcart.sql` > click the first lightning icon.
- **Command Prompt**, from the GlowCart folder: `mysql -u root -p < database/glowcart.sql`

You should see "GlowCart database created successfully".

## 3. Set your MySQL password

Open `src/main/resources/db.properties` and configure your local MySQL credentials.

For cloud deployment, configure these environment variables:

- DB_URL
- DB_USER
- DB_PASSWORD

If MySQL uses another port, change `3306` in `db.url`. **Build the project again after every change to this file.**

## 4. Run the project

### Option A: Eclipse

Use **Eclipse IDE for Enterprise Java and Web Developers**.

1. File > Import > Maven > **Existing Maven Projects**. Choose the `GlowCart` folder and click Finish. Wait until the progress bar at the bottom right stops.
2. Window > Preferences > Java > Installed JREs: JDK 17 should be in the list and selected.
3. Window > Preferences > Server > Runtime Environments > Add > **Apache Tomcat v9.0**. Choose your Tomcat folder and JDK 17.
4. Right-click the project > Run As > **Run on Server** > Tomcat v9.0 > Finish.
5. Open <http://localhost:8080/GlowCart/>

If Eclipse shows red marks after the import, right-click the project > Maven > **Update Project** > OK.

### Option B: VS Code

1. File > Open Folder > choose the `GlowCart` folder. Accept the recommended extensions (Extension Pack for Java, Community Server Connectors).
2. Press **Ctrl+Shift+B**. This runs `mvn clean package` and creates `target/GlowCart.war`.
3. In the Explorer side bar, find **Servers** > right-click Community Server Connector > **Create New Server** > No, use server on disk > choose your Tomcat 9 folder.
4. Right-click `target/GlowCart.war` > **Run on Server** > choose Tomcat. If asked for optional deployment settings, choose No.
5. Right-click the server > **Publish Server (Full)**.
6. Open <http://localhost:8080/GlowCart/>

### Option C: without an IDE (works everywhere)

1. In the GlowCart folder run `mvn clean package`.
2. Copy `target/GlowCart.war` into Tomcat's `webapps` folder.
3. Start Tomcat: `bin\startup.bat` on Windows, or `bin/startup.sh` on Linux and macOS.
   Tomcat needs the `JAVA_HOME` environment variable to point to JDK 17.
4. Open <http://localhost:8080/GlowCart/>

## 5. Demo logins

| Who | Address | Login | Password |
|---|---|---|---|
| Customer | `/GlowCart/login` | `ananya@example.com` | `Customer@123` |
| Customer | `/GlowCart/login` | `rahul@example.com` | `Customer@123` |
| Customer | `/GlowCart/login` | `meera@example.com` | `Customer@123` |
| Admin | `/GlowCart/admin/login` | `admin` | `Admin@123` |

These are for a local demonstration only.

## 6. Common problems

| What you see | Cause | Solution |
|---|---|---|
| "GlowCart cannot use its database" | MySQL is stopped, the script was not run, or the password is wrong | Check steps 2 and 3, then build again |
| `ClassNotFoundException: javax.servlet...` or 404 on every page | Tomcat 10 or 11 | Use Tomcat 9 |
| `invalid target release: 17` or `release version 17 not supported` | Maven uses an older JDK | Set `JAVA_HOME` to JDK 17 and open a new terminal |
| Port 8080 already in use | Another Tomcat or program is running | Stop it, or change `port="8080"` in Tomcat's `conf/server.xml` |
| `mvn` is not recognized | Maven is not in PATH | Add Maven's `bin` folder to PATH, or use Eclipse |
| `Could not resolve dependencies` | No internet, or a college firewall | Connect to another network for the first build |
| `The '<' operator is reserved` | PowerShell | Use Command Prompt or Workbench for the SQL script |
| A CSS change does not appear | Browser cache | Press Ctrl+F5 |

## 7. Project folders

```
GlowCart/
├── pom.xml                      Maven settings and libraries
├── README.md
├── database/glowcart.sql        tables and sample data
├── docs/PROJECT-GUIDE.md        testing, work division and viva notes
└── src/main/
    ├── java/com/glowcart/
    │   ├── model/               data classes (Product, Order, User ...)
    │   ├── dao/                 all SQL, using PreparedStatement
    │   ├── servlet/             customer servlets
    │   ├── servlet/admin/       admin servlets
    │   ├── filter/              login checks and menu data
    │   └── util/                connection, passwords, validation, images
    ├── resources/db.properties  database settings
    └── webapp/
        ├── css/  images/  fonts/
        ├── META-INF/context.xml cookie protection
        └── WEB-INF/
            ├── web.xml
            └── views/           JSP pages (admin pages in views/admin)
```

## 8. Product pictures

The pictures that come with the project are in `src/main/webapp/images`. They are 3D-rendered images made for GlowCart, so there are no copyright problems. The database stores the older `.svg` names, and `ImageUtil.getImageUrl` changes them to the `.jpg` files. To use your own photo, open Admin > Products > Edit and choose a file. Uploaded pictures are saved in a `glowcart-uploads` folder in the home folder of the user who runs Tomcat, so building the project again does not delete them.

The fonts (Newsreader and Instrument Sans) are free under the SIL Open Font License. The licence files are in the `fonts` folder.
