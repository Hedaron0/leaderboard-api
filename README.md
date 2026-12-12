# leaderboard-api

## About

A leaderboard API for a small platformer game. Players log in and post their runs (score and time) on a level. Anyone can see the leaderboard of a level. The admin adds, edits and closes levels.

There are three tables: `app_user`, `level` and `run`. A run belongs to one level and to one user (the owner).

## Setup

You need JDK 21 and MySQL 8. Run these in the project folder:

```
mysql -u root -p -e "source setup.sql"
mysql -u lbapp -p leaderboarddb -e "source reset.sql"
```

On Windows, if `mysql` is not found, use the full path in PowerShell: `& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"` instead of `mysql`.

- `setup.sql` makes the database and the `lbapp` user. Run it once.
- `reset.sql` makes the tables and the sample data. The password of `lbapp` is `lbapp1234`.

Sample accounts:

| Username | Password | Role |
|---|---|---|
| admin | admin1234 | ADMIN |
| mina | mina1234 | USER |
| omar | omar1234 | USER |

These settings can be changed with environment variables. On your own PC the default values are enough.

| Variable | What it is |
|---|---|
| `DB_PASSWORD` | password of `lbapp` |
| `JWT_SECRET` | key that signs the tokens, at least 32 characters |
| `CORS_ORIGINS` | address of the client, default `http://localhost:5173` |

## Run

```
./gradlew bootRun
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- `api.http` calls all endpoints and errors. Run `reset.sql` first, then run the file from top to bottom.

Tests (run `reset.sql` first, they use the sample data):

```
./gradlew test
```

## API

| # | Method | Path | Who | Success | Errors |
|---|---|---|---|---|---|
| A1 | POST | `/api/auth/signup` | anyone | 201 | 400, 409 |
| A2 | POST | `/api/auth/login` | anyone | 200 + token | 400, 401 |
| P1 | POST | `/api/levels` | admin | 201 + Location | 400, 401, 403, 409 |
| P2 | GET | `/api/levels?open=true` | anyone | 200 | 400 |
| P3 | GET | `/api/levels/{id}` | anyone | 200 | 404 |
| P4 | PUT | `/api/levels/{id}` | admin | 200 | 400, 401, 403, 404, 409 |
| P5 | DELETE | `/api/levels/{id}` | admin | 204 | 401, 403, 404, 409 |
| C1 | POST | `/api/levels/{id}/runs` | logged in | 201 + Location | 400, 401, 404, 409 |
| C2 | GET | `/api/levels/{id}/runs` | anyone | 200 | 404 |
| C3 | GET | `/api/runs/mine` | logged in | 200 | 401 |
| C4 | GET | `/api/runs/{id}` | owner or admin | 200 | 401, 403, 404 |
| C5 | PUT | `/api/runs/{id}` | owner | 200 | 400, 401, 403, 404, 409 |
| C6 | DELETE | `/api/runs/{id}` | owner or admin | 204 | 401, 403, 404 |

C2 is the leaderboard: highest score first. If two scores are the same, the faster run is first.

## Rules

| Rule | What | Status | Message | Where |
|---|---|---|---|---|
| A | No new or changed runs on a closed level | 409 | `level 4 is closed` | `RunService.checkRules` |
| B | The score can not be higher than the max score of the level | 400 | `score must be between 0 and 5000 for level 1` | `RunService.checkRules` |
| C | Only the owner can change a run | 403 | `run 1 belongs to another player` | `RunService.checkOwner` |
| D | Only an admin can add, change or delete levels | 403 | `admin role required` | `SecurityConfig` |

Order of the checks for C1 and C5: 400 (wrong fields), 404, 403 (rule C, only C5), 400 (rule B), 409 (rule A).

A level that has runs can not be deleted (409), and level names are unique (409).

## Authentication

Passwords are saved as BCrypt hashes. Login returns a JWT that is valid for 30 minutes. Send it with the request:

```
Authorization: Bearer <token>
```

The token has the username and the role. The owner of a run always comes from the token, not from the request body.

## Errors

Every error has the same shape:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "level 4 is closed",
  "path": "/api/levels/4/runs",
  "fieldErrors": []
}
```

`fieldErrors` is filled when a field is missing or wrong.

## Docker (bonus)

If Docker Desktop is installed, this starts MySQL and the app together:

```
docker compose up --build
```

MySQL runs `reset.sql` on the first start. The API is on http://localhost:8080 as before. To start again with fresh data: `docker compose down -v`, then `docker compose up --build`.

## Client

One HTML page with JavaScript, `client/index.html`. Start the server, then:

```
cd client
java -m jdk.httpserver -p 5173
```

Open http://localhost:5173. You can log in, see the levels, post a run and see your own runs. If the server says no, the message is shown in the red box.

## AI use

I used AI as a helper tool, to write and to understand the code. I checked it with the tests and by running `api.http` from top to bottom.
