## Annual Payslip Generator (APG)

An internal payroll utility built with Spring Boot, Vaadin and JasperReports. APG imports monthly payroll Excel
files, persists employee income and tax data (embedded MariaDB by default), and generates consolidated annual
payslips as downloadable PDF reports.

This README summarizes what the application does, how to build and run it locally, important configuration
options, and troubleshooting tips.

## Key features

- Vaadin UI for administration and operations: Dashboard, Company Settings, Import/Upload, Reports, Users.
- Batch Excel importer (Apache POI) that parses a custom payroll workbook (expects a `DIPE` sheet and a monthly
  data sheet) and stores rows to `employees`, `income_information` and `tax_information` tables.
- Annual PDF payslip generation using JasperReports and JRXML templates located at `src/main/resources/reports`.
- Embedded MariaDB (mariaDB4j) for one-click local runs; also supports connecting to an external MariaDB/MySQL.
- Basic Spring Security integration with `User`/`Role` entities and role-restricted views (e.g., settings & import).

## Project layout (important folders)

- `src/main/java/cm/ndicsonlabs` — application packages
  - `apg` — application feature code (entities, repositories, services, UI views)
  - `base` — shared UI components (e.g., `MainLayout`)
- `src/main/resources` — resources
  - `application.properties` — runtime configuration
  - `reports/` — JasperReports JRXML templates used to build PDFs
  - `images/` — images referenced by reports
- `pom.xml` — Maven build and dependency management

## Quick start — development (embedded DB)

The project is configured to use an embedded MariaDB via `mariaDB4j` for a near zero-config local experience.

1. From the project root run the packaged Maven wrapper (Windows PowerShell):

```powershell
.\mvnw spring-boot:run
```

2. Open a browser at http://localhost:8085 (default port may be overridden via `APG_PORT`).

What happens by default:
- The embedded MariaDB instance will be initialized with base directory `./db` and database name `apgappdb`.
- The application uses Hibernate `ddl-auto=update` to create/update tables. This is convenient for development but
  not recommended for production.

## Configuration and environment variables

Core runtime settings are in `src/main/resources/application.properties`. Important environment variables you can
use to override defaults at runtime:

- APG_PORT — HTTP port (default 8085)
- APG_DB_PORT — MariaDB port for embedded DB (default 3337)
- APG_DB_USERNAME — DB root user for embedded DB (default root)
- APG_DB_PASSWORD — DB root password for embedded DB (default root)
- APG_DB_NAME — DB schema name (default apgappdb)

Example (PowerShell):

```powershell
$env:APG_PORT=9090; $env:APG_DB_PORT=3340; .\mvnw spring-boot:run
```

If you prefer to use an external MariaDB/MySQL instance, set the following properties (in `application.properties` or
via env vars) and comment out embedded MariaDB properties:

- spring.datasource.url=jdbc:mariadb://host:3306/payroll_db?createDatabaseIfNotExist=true&serverTimezone=Africa/Lagos
- spring.datasource.username=YOUR_DB_USER
- spring.datasource.password=YOUR_DB_PASSWORD

Also ensure `spring.jpa.properties.hibernate.dialect` and driver settings match your DB.

## Importing payroll Excel files

The import logic expects workbooks with a sheet named `DIPE` (used to map CNPS numbers) and a monthly data sheet
with rows of employees. Use the Import view in the UI or the Upload page. Uploaded files are parsed by
`ExcelProcessorService` (Apache POI) and persisted to the following tables:

- `employees` — Employee metadata (serialNumber, name, category, cnps)
- `income_information` — monthly income fields
- `tax_information` — monthly tax amounts

Notes on file format
- The code contains constants mapping expected column indices — if your Excel format differs, update
  `ExcelProcessorService` accordingly.

## Generating reports (PDF)

Use the Reports / Generate Payslip UI or `Upload & Process Files` view which provides a download button for the
compiled PDF. Report generation uses `ReportService` + JasperReports. JRXML templates live under
`src/main/resources/reports` and reference images in `src/main/resources/images`.

If the report generation fails, typical causes are missing JRXML templates or missing images. Check application logs
(`logs/apg_application.log`) for stack traces.

## Security

The project uses Spring Security. `User` entities are mapped in `apg.entity.User` and use roles from `Role`.
Some views are restricted to `ADMIN` (e.g., `SettingsView`). You can pre-seed users by creating entries in the
`users` table or by adding application startup scripts.

## Building a production artifact

Create a JAR using Maven wrapper:

```powershell
.\mvnw -DskipTests package
```

Then run the JAR:

```powershell
java -jar target\apgapp-1.0-SNAPSHOT.jar
```

To build a Docker image, use the included Dockerfile in the project root. The Dockerfile may expect that the app
is packaged first. A simple multistep approach:

```powershell
.\mvnw -DskipTests package; docker build -t ndicsonlabs/apgapp:latest .
```

## Troubleshooting

- Embedded DB not starting: check that the configured `mariaDB4j.dataDir` has write permissions.
- Port conflicts: override `APG_PORT` environment variable.
- Jasper report errors: ensure JRXML files exist (`src/main/resources/reports/anual_payslip.jrxml`) and
  image paths in `ReportService` match `src/main/resources/images` files.
- Excel parsing errors: verify the workbook layout (sheet names and column indices) match `ExcelProcessorService`.

Logs are written to `logs/apg_application.log` and console.

## Next steps and recommendations

- Move from `spring.jpa.hibernate.ddl-auto=update` to a migration tool such as Flyway or Liquibase for
  production schema management. See the detailed guidance below.
- Add integration tests that exercise the Excel import and report generation end-to-end using sample files.
- Add Docker Compose for local multi-container setups (app + database) and a small CI pipeline to build/test the
  artifact.

### Using Flyway for production migrations (recommended)

This project includes Flyway configuration and an example initial migration under
`src/main/resources/db/migration/V1__init_schema.sql`. Follow these steps when moving to Flyway-managed
deployments:

1. Fresh production DB (no existing schema)
   - Configure production datasource (see `application-prod.properties` for an example) and ensure
     `spring.jpa.hibernate.ddl-auto=none` in production.
   - Start the application (or run Flyway from CI); Flyway will apply `V1__*.sql` and any later migrations.
   - Example: run Flyway migrate locally (replace placeholders):

```powershell
mvn -DskipTests flyway:migrate -Dflyway.url=jdbc:mariadb://DB_HOST:3306/DB_NAME -Dflyway.user=DB_USER -Dflyway.password=DB_PASS
```

2. Adopting Flyway for an existing DB (schema already present)
   - Take a full backup of the existing database before attempting any migration.
   - Use Flyway baseline to record the current schema state as the baseline version (run once):

```powershell
mvn -DskipTests flyway:baseline -Dflyway.url=jdbc:mariadb://DB_HOST:3306/DB_NAME -Dflyway.user=DB_USER -Dflyway.password=DB_PASS -Dflyway.baselineVersion=1
```

   - After baselining, future migrations (files named `V2__*.sql`, `V3__*.sql`, etc.) will be applied normally with
     `flyway:migrate` or automatically at application startup if Flyway is enabled.

3. Adding new schema changes
   - Add a new SQL file in `src/main/resources/db/migration` with an incremented version number, e.g.
     `V2__add_index_to_employees.sql`.
   - Prefer small, reversible migrations in production and test them in a staging environment first.

4. CI integration example
   - In CI (e.g., GitHub Actions), run Flyway migrate against the target staging DB before deploying the new
     application artifact:

```yaml
# example step (GitHub Actions)
# - name: Run Flyway migrations
#   run: mvn -DskipTests flyway:migrate -Dflyway.url=${{ secrets.DB_URL }} -Dflyway.user=${{ secrets.DB_USER }} -Dflyway.password=${{ secrets.DB_PASS }}
```

Notes and cautions
- `spring.flyway.baseline-on-migrate=true` is helpful when first enabling Flyway on an existing schema, but use it
  only after reviewing and backing up the database.
- Validate that your initial migration (`V1__init_schema.sql`) matches the actual JPA entities and production needs
  (data types, nullable constraints, indices, and numeric precision for currency).
- For more advanced migration needs (Java-based migrations, checksums, branch-based release workflows) see
  Flyway documentation: https://flywaydb.org/documentation/.

If you prefer Liquibase, the same principles apply: replace Flyway dependency with Liquibase and store XML/YAML/SQL
changelogs in `src/main/resources/db/changelog` and run Liquibase during CI or at startup.

## Source and license

See `LICENSE.md` at the repository root for license details.

---

If you'd like, I can:
- add a Docker Compose file that starts the app and a dedicated MariaDB container,
- create a small example Excel to use in tests, or
- add a CI workflow that builds the JAR and runs unit tests.
