# Gym CRM

Gym CRM runs the same Spring Boot JAR in every environment. Select one profile at startup.

| Profile | Purpose | Practice database | Hibernate schema mode | Connection variables |
| --- | --- | --- | --- | --- |
| `local` | Work on your machine | `gym_crm_local` | `update` | `DB_LOCAL_URL`, `DB_LOCAL_USERNAME`, `DB_LOCAL_PASSWORD` |
| `dev` | Integrate changes using disposable data | `gym_crm_dev` | `update` | `DB_DEV_URL`, `DB_DEV_USERNAME`, `DB_DEV_PASSWORD` |
| `stg` | Rehearse a release against a prepared schema | `gym_crm_stg` | `validate` | `DB_STG_URL`, `DB_STG_USERNAME`, `DB_STG_PASSWORD` |
| `prod` | Run with a provisioned production database | `gym_crm_prod` | `validate` | `DB_PROD_URL`, `DB_PROD_USERNAME`, `DB_PROD_PASSWORD` |

## Prepare the practice databases

On a local MySQL instance, create four separate databases with an administrative account.

```sql
CREATE DATABASE gym_crm_local;
CREATE DATABASE gym_crm_dev;
CREATE DATABASE gym_crm_stg;
CREATE DATABASE gym_crm_prod;
```

Supply the three connection variables for the chosen profile through your shell or IDE run configuration. For example, in PowerShell:

```powershell
$env:DB_LOCAL_URL = 'jdbc:mysql://localhost:3306/gym_crm_local'
$env:DB_LOCAL_USERNAME = Read-Host 'MySQL username'
$env:DB_LOCAL_PASSWORD = Read-Host 'MySQL password' -MaskInput
```

Use credentials scoped to each database and keep them out of the repository. Give the local and development practice accounts permission to create and update tables. Give the staging and production application accounts permission to read and write application data, including the training-type catalog. Use a separate administrative account to prepare their schemas.

## Build and run

```powershell
mvn clean verify
java -jar target/gym-crm-project-1.0-SNAPSHOT.jar --spring.profiles.active=local
```

Start `local` once to create the tables. For the practice staging and production databases, export the table definitions and import them into the empty databases using the MySQL command-line clients. Run these commands from the same directory and replace `schema_admin` with your administrative username.

```powershell
mysqldump --user=schema_admin --password --no-data --result-file=gym-crm-schema.sql gym_crm_local
mysql --user=schema_admin --password --database=gym_crm_stg --execute="source gym-crm-schema.sql"
mysql --user=schema_admin --password --database=gym_crm_prod --execute="source gym-crm-schema.sql"
```

Set the corresponding connection variables and replace `local` in the launch command with `dev`, `stg`, or `prod`. For shared deployments, provision schema changes before starting the application. After Hibernate creates or validates the schema, the application inserts any missing training types. The repository tests use H2 and run independently of these MySQL profiles.

## Allow a browser frontend to call the API

Set `CORS_ALLOWED_ORIGINS` to a comma-separated list of exact frontend origins for the selected environment. Each origin includes its scheme, host, and port when it uses a nondefault port. If the variable is unset, the API allows no cross-origin browser access.

For a frontend served locally on port 3000:

```powershell
$env:CORS_ALLOWED_ORIGINS = 'http://localhost:3000'
```

The policy covers the business API routes and allows `GET`, `POST`, `PUT`, `PATCH`, and `DELETE`. Browser requests can send `Authorization` and `Content-Type`, and read the `Location` response header. The API uses Bearer tokens in the `Authorization` header and does not enable cross-origin cookie credentials. A browser preflight for an allowed origin can succeed without a token. The subsequent request to a protected route must still include a valid Bearer token.

## Revoked token cleanup

A background task removes expired revocations every five minutes. Revocations are retained for an additional 60 seconds after expiration to cover the JWT validator clock tolerance.
