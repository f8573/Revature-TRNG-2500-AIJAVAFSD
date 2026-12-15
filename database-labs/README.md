# Local MySQL and MongoDB Lab Setup

This Compose stack runs only on localhost and uses named Docker volumes so the lab databases stay available between restarts. It does not contain production data. The first start imports the MySQL `Users` fixture and the MongoDB `shop` and `college` fixtures.

## Start

1. Copy `.env.example` to `.env.local` and set local passwords. Keep `.env.local` private; Git ignores it.
2. From this folder, run `docker compose --env-file .env.local up -d`.
3. Wait until `docker compose --env-file .env.local ps` reports both services healthy.

Connections:

- MySQL: `127.0.0.1:3307`, database `testdb`, user/password from `.env.local`.
- MongoDB: `mongodb://127.0.0.1:27018`, authenticate as the root user from `.env.local` against `admin`.

MySQL Connector/J applications can use `jdbc:mysql://127.0.0.1:3307/testdb` and the MySQL username/password. Stop the containers with `docker compose --env-file .env.local stop`. Removing the stack with `down -v` deletes its lab data.

The official MySQL image is pinned to 8.4 LTS and the official MongoDB image to 9.0.8. Fixture initialization scripts run only when Docker creates fresh volumes; rerunning them against existing volumes would duplicate inserts.
