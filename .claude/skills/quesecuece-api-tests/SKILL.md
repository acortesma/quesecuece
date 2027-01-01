---
name: quesecuece-api-tests
description: "Governs the Bruno API tests of quesecuece in api-tests/: which flow a request belongs to, what it asserts, how it validates the frontend contract and how runs are reported. Use it whenever an endpoint is added, changed or removed, or a feature is checked against its agreed rules over HTTP, even if the user does not mention Bruno. Trigger: creating, changing, running or debugging a Bruno request, flow or environment, or checking API coverage."
metadata:
  version: "1.0"
---

# Quesecuece API Tests

Scope of Bruno, contract with the frontend and when each environment runs: [`docs/tecnica/desarrollo.md`](../../../docs/tecnica/desarrollo.md). Placement: `quesecuece-structure`.

## Requests

| Action | Contract |
|---|---|
| Create, extend or fix tests; check a feature | Follow "Steps". |
| Run tests | Run what was asked and change no file. Report results and coverage gaps without filling them. |

## Flows

- Test a flow that a person completes (add a product, see it in the list, check it off), NEVER an isolated endpoint. A read that belongs to no flow goes directly in its module folder.
- Cover each endpoint in at least one flow, with its main behavior. Edge cases and error variants belong in JUnit.
- Name the folder after the flow and number its requests: `api-tests/shopping/finish-purchase/01-add-item.bru`, with `seq` in the same order.
- Place a flow that crosses modules in the module of the endpoint that triggers the effect.
- Extend the flow that already covers the behavior before creating another.
- Create inside the flow all the data it needs, with names unique per run; NEVER depend on another flow or on existing data. Do not clean up: the database is disposable.

## Request files

| Topic | Contract |
|---|---|
| URL | `{{baseUrl}}` + the path of the endpoint constant |
| Coverage | Tag with the endpoint constant, as `quesecuece-structure` defines; search for that tag to know whether an endpoint is covered |
| Production | Add the tag `smoke` only to a `GET` that changes nothing and passes alone, without variables captured by another request |
| Assertions | Status first, then the contract, then the values that prove the flow's rule |
| Contract | `expect(res.getBody()).to.have.jsonSchema(require("./contracts/{name}.js"))`; the path starts at the collection root. NEVER write a schema inside a request |
| Captured values | `bru.setVar` in `script:post-response`, read as `{{name}}`; NEVER write them to an environment |
| Missing data | Fail with a message that names what is missing; NEVER pass because a list is empty |
| Effect of a module event | Repeat the read until the effect appears or 5 seconds pass; listeners are asynchronous. NEVER use a single fixed wait |
| Shared script | `api-tests/lib/{name}.js` from the second use, loaded with `require("./lib/{name}.js")` |
| Authentication | Obtain the session in the collection or folder script; requests use `auth: inherit`. Ask the user before choosing the mechanism while [`arquitectura.md`](../../../docs/tecnica/arquitectura.md#por-decidir) lists it as undecided |
| Secrets | Pass them with `--env-var` from the process environment; NEVER commit or print them |

## Steps

1. Read the agreed rule in `docs/negocio/` or `docs/etapas/`, and the controller and DTOs of the endpoint.
2. Search `api-tests/` for the endpoint constant and choose the flow to extend or create.
3. Before changing or deleting a request, search for its file name in `bru.runRequest` calls and for the variables it captures; update every consumer.
4. Write the requests and run the flow against the local backend.
5. Break one expected value, confirm that the test fails, and restore it.
6. Run the whole collection.

## Runs

From `api-tests/`:

| Goal | Command |
|---|---|
| One flow | `bru run {module}/{flow} -r --env local` |
| Whole collection | `bru run -r --env local` |
| Production | `bru run -r --env prod --tags smoke` |

- NEVER run against `prod` without `--tags smoke`.
- Check the number of requests in the summary: a run that matches none exits with code 0.

## Failures

| Cause | Action |
|---|---|
| The backend breaks an agreed rule or the contract | Fix the backend in the same PR; NEVER loosen the assertion or leave the test failing |
| The rule changed | Update the test and the documentation in the same PR |
| The frontend needs different data | Change its Zod schema and regenerate the contracts; NEVER edit `api-tests/contracts/` |

## Output Contract

Report the flows extended and created, one verdict per agreed rule taken from the `bru run` output, the endpoints left uncovered and any backend defect found.
