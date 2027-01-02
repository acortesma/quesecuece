# Qué se cuece

PWA that removes the mental load of home cooking: pantry, shopping list, recipes and weekly menus. Find any product rule or decision through [`docs/README.md`](docs/README.md).

## Layout

| Path | Content |
|------|---------|
| `backend/` | Java, Spring Boot, Spring Modulith |
| `frontend/` | React, TypeScript, Vite, Tailwind CSS |
| `docs/` | Product rules, decisions and stages, in Spanish |

## Commands

Backend, from `backend/`; `verify`, `test-run` and the image need Docker running.

| Goal | Command |
|------|---------|
| All tests, as in CI | `./mvnw verify` |
| Tests without Docker | `./mvnw test` |
| Format the code | `./mvnw spotless:apply` |
| Run locally with a disposable PostgreSQL | `./mvnw spring-boot:test-run` |
| Build and check the deployable image | `./mvnw clean package && docker build --tag quesecuece . && ./scripts/check-image.sh quesecuece` |

Frontend, from `frontend/`.

| Goal | Command |
|------|---------|
| Install dependencies | `npm ci` |
| All checks, as in CI | `npm run format:check && npm run lint && npm test && npm run build` |
| Format the code | `npm run format` |
| Run locally | `npm run dev` |

## Rules

- Load `quesecuece-structure` before creating, moving or naming code.
- Load `quesecuece-api-tests` before creating, changing or running Bruno tests, and when adding or changing an endpoint.
- Load `quesecuece-docs` before changing behavior or `docs/`; update the documentation in the same PR.
- Write everything inside `backend/` and `frontend/` in English: identifiers, comments, tests, API paths and logs. Only text shown to app users is in Spanish.
- Write commits and the titles of issues and pull requests in English; write their bodies and `docs/` in Spanish.
- Ship an API change and the screen that uses it in the same PR.
- Follow [how work is organized](docs/tecnica/desarrollo.md#cómo-se-organiza-el-trabajo) when creating, starting, pausing or closing an issue.
- Use free tiers only; ask before adding a service that can charge.
- This repository is public: never commit secrets, personal data or employer-internal content.
- When a skill in `.claude/skills/` does not fit this project, edit it instead of adding an exception elsewhere; if `THIRD_PARTY_LICENSES.txt` lists it, record the change there.

## Backend behavior

- Load `spring-boot-design` before writing production Java and `spring-boot-testing` before writing its tests.
- Mark what can be null with `@Nullable` from JSpecify; everything else is non-null and NullAway fails the build otherwise. Never suppress it without a comment that gives the reason.
- Return `ProblemDetail` for every HTTP error.
- Consume module events with `@ApplicationModuleListener`; it runs asynchronously in its own transaction, so make each listener idempotent and delegate to one use case.

## Frontend collaboration

The user reviews backend code confidently and is learning React.

- Agree on the mobile sketch of a screen with the user before coding it.
- Explain each React concept the first time it appears in the code.
- Give every control an accessible name, and cover loading, empty and error states on every screen that fetches data.
