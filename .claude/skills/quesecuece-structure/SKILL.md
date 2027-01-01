---
name: quesecuece-structure
description: "Defines the domain-first structure of quesecuece: Spring Modulith modules in the backend and Scope Rule features in the React frontend. Use it whenever code is created, moved or named in backend/, frontend/ or api-tests/, even if the user does not mention structure. Trigger: new module, feature, class, component, hook, folder, or a doubt about where code belongs."
metadata:
  version: "1.10"
---

# Quesecuece Structure

## Hard Rules

- Name top-level folders after the business domain; technical folders exist only inside a module or feature.
- Take module names from the `Módulos` table in [`docs/tecnica/arquitectura.md`](../../../docs/tecnica/arquitectura.md#módulos) and use the same name in backend and frontend; ask the user before adding a module.
- Name everything in English, domain concepts included (`ProductPurchasedEvent`, `PantryContainer`).
- Create a folder only when its first file exists.
- This skill overrides any global skill on placement, naming and data ownership.

## Backend

Base package: `io.acm.quesecuece`.

```text
shopping/
  ShoppingAPI.java              facade for other modules
  ProductPurchasedEvent.java    published event
  domain/{models,entities,repositories,exceptions}/
  application/{usecase,inputs,mappers,services}/
  infra/inbound/rest/{controllers,dtos,mappers}/
  infra/inbound/events/
  infra/outbound/
  config/
```

| Artifact | Folder | Naming |
|----------|--------|--------|
| Module facade, types in its signatures | module root | `{Module}API` |
| Published event | module root | `*Event`, past tense |
| Business model returned by the use cases, value object | `domain/models/`; module root when the facade returns it, never a copy in each | domain name; `*View` for a model exclusive to one read |
| JPA entity or MongoDB document | `domain/entities/` | `*Entity`, `*Document` |
| Repository | `domain/repositories/` | `*Repository` |
| Error catalogue of the module | `domain/exceptions/` | `{Module}ErrorCode` |
| Business operation | `application/usecase/` | `*Usecase` |
| Input of a use case | `application/inputs/` | `*Cmd`, `*Query` |
| Mapper from entity to business model | `application/mappers/` | `*Mapper` |
| Logic reused by 2+ use cases | `application/services/` | `*Service` |
| REST controller | `infra/inbound/rest/controllers/` | `*Controller` |
| OpenAPI documentation of a controller | `infra/inbound/rest/controllers/` | `*ControllerDoc` |
| Endpoint constants of the module | `infra/inbound/rest/` | `{Module}Endpoints` |
| Mapper between REST DTOs and application types | `infra/inbound/rest/mappers/` | `*ApiMapper` |
| REST DTO | `infra/inbound/rest/dtos/` | `*Request`, `*Response` |
| Listener of another module's event | `infra/inbound/events/` | `*Listener` |
| Client of an external system | `infra/outbound/` | `*Client` |

- Each module owns its entities and repositories; other modules never reference them.
- Start every API path with `/api/{module}/`.
- Prefix every table with its module, in singular: `pantry_item`.
- Add a foreign key to a table of another module only when the module may already depend on it; the entity stores the id, NEVER a JPA relationship.
- Place migrations in `backend/src/main/resources/db/migration/` as `V{yyyyMMddHHmm}__{module}_{change}.sql`; each one changes the tables of one module.
- Only the module root is public, except in `shared/`, which opens a folder to the other modules with `@NamedInterface` in its `package-info.java`. Never declare a module `Type.OPEN` to silence a violation.
- Any module may use `shared/` and query `CatalogAPI`; ask the user before introducing any other dependency between modules.
- `shared/exceptions/` holds the only exception, `BusinessException`, with `ErrorCode` and `ErrorType`; `shared/infra/inbound/rest/GlobalExceptionHandler` is the only error handler.
- Give a module facade one method per need: `findProduct(id)` returns an `Optional`, `findProducts(ids)` a list.
- Every direct subpackage of the base package is a Modulith module, including `shared/`; add one only for code used by 2+ modules.
- Allowed dependencies inside a module: `infra` → `application`, `domain`; `application` → `domain`; `domain` → none of them. Inbound adapters never use repositories.
- Keep `ModularityTest` and `ArchitectureTest` passing; ask the user before relaxing a rule. When a placement rule here changes, change `ArchitectureTest` in the same PR.

## Frontend

```text
src/
  app/                          bootstrap, routes, layout
  features/pantry/
    PantryContainer.tsx         state and data
    components/                 presentational, props only
    hooks/
    api/
  shared/                       code used by 2+ features
    ui/
    api/
```

| Usage | Placement |
|-------|-----------|
| 1 feature | inside that feature |
| 2+ features | `shared/` |
| Uncertain future reuse | inside the feature; move it when the second consumer appears |

- Allowed imports: `app` → `features`, `shared`; `features` → `shared`; `shared` → `shared` only.
- A feature never imports another feature; compose features in `app/`.
- Only containers and hooks fetch data or hold domain state; components in `components/` receive props.
- Place each component or hook test next to the file it covers.
- Declare the Zod schema of each API response in the `api/` folder of its feature and infer the TypeScript type from it; never write the type or the JSON Schema by hand.

## Tests across backend and frontend

Purpose of each tool: [`docs/tecnica/desarrollo.md`](../../../docs/tecnica/desarrollo.md).

| Test | Placement |
|------|-----------|
| Bruno request | `api-tests/{module}/{flow}/`, or `api-tests/{module}/` for a read outside any flow; tagged with the name of the endpoint constant it calls (`ADD_PANTRY_ITEM`) |
| Bruno environment | `api-tests/environments/`: `local`, `ci`, `prod`; never store secrets in them |
| JSON Schema generated from Zod | `api-tests/contracts/{name}.js`, ignored by Git |
| Playwright journey | `frontend/e2e/{journey}.spec.ts` |
