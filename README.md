# GPU-project
Repository for Geese Protection Unit Project

## Run the full stack with Docker Compose

Docker Compose automatically reads the root `.env` file and builds/starts the Angular UI, Spring Boot API, and PostgreSQL database:

1. Copy `.env.example` to `.env` in the repository root and set your values.
2. From the repository root, run `docker-compose up --build`.
3. Open the UI at `http://localhost:4200`. The API is available at `http://localhost:8081` and PostgreSQL at `localhost:5432`.

The frontend Nginx server forwards requests under `/api/` to the backend (for example, `/api/currencies`). PostgreSQL data is kept in the named `postgres-data` volume. Use `docker-compose down -v` to remove the containers and database volume.

PostgreSQL uses `DB_PASSWORD` only when initializing an empty data volume. If you change it after the volume has been created, update the PostgreSQL role password to match or recreate the database volume; `docker-compose down -v` deletes the database data.

The container build uses Java 25 to match the Maven project configuration. Replace the development credentials/secrets before using this setup outside a local development environment.

## Important Links
 - [.yaml files](https://github.com/neueda-kestrel/leap-analysts/tree/main/shared/contracts)
 - [Goose Team Planning Board](https://app.hacknplan.com/p/244489/dashboards/project)
