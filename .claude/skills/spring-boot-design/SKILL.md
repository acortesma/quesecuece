---
name: spring-boot-design
description: "Guides how Spring Boot production code behaves and reads: use case shape, transactional scope, error contract, security model, adapter responsibilities, OpenAPI documentation, Lombok, Java idioms and comments. Use it whenever Java is written, changed or reviewed under src/main, even if the user does not mention architecture. Trigger: writing a use case, controller, listener or scheduled job, or deciding transactions, error handling, validation or security."
metadata:
  version: "1.2"
---

# Spring Boot Design

## Hard Rules

### Use case
- One public entry point, `execute(...)`, whatever the operation.
- `execute()` order: load the data, with `orElseThrow` when it must exist → one `validate(...)` with the remaining rules → business steps in private methods named after each step.
- A write returns the aggregate it changed, as it ended up, with other aggregates only by id; a delete returns nothing.
- A read returns the model shared by the use cases. Create a `*View` only when adding its data to the shared model would distort it for the other use cases.
- Repositories only read and save; the use case decides what to do with the outcome.
- When two people can create the same record at the same time, back it with a unique constraint; if the existing record is a valid outcome, the use case catches `DataIntegrityViolationException` and returns it, or rethrows when it finds none.
- Map entity to model in an application mapper and model to response in an API mapper; the response picks the fields that the endpoint needs.

### Validation
- Place each check by what it needs, and never repeat it in another place:

| Check | Place |
|-------|-------|
| Shape of the input: required, length, format | Bean Validation annotations on the request, with `@Valid` in the controller |
| Always true for a type, state changes included | Constructor and methods of the entity or value object |
| Needs stored data or another object | `validate(...)` of the use case; the existence of a record, when loading it |

- Throw on the first failure in the type and in `validate()`.

### Transactions
- `@Transactional` lives on use cases, never on controllers.
- NEVER rely on same-class `@Transactional` calls: Spring proxies do not intercept them.
- `@Transactional(readOnly = true)` for reads, `@Transactional` for writes, none without database access or when the use case recovers from a duplicate insert, its only write: a transaction cannot read after a failed insert.

### Inbound adapters
- Controllers, message listeners and scheduled jobs translate the input, delegate to exactly ONE use case and translate its result. NEVER business logic, and NEVER a direct call to an application service or a repository.
- No `try/catch` in a controller: let the exception reach the error handler.
- Return the object, or `void` without payload, and declare the status with `@ResponseStatus`, 200 included: springdoc drops the success response of an endpoint that documents an error without it. Use `ResponseEntity` only when the endpoint sets headers or its status varies.
- Take every path from the endpoint constants of the module, NEVER an inline string: one constant per operation with the full path, in a class because annotations need compile-time constants.

### Error contract
- `ProblemDetail` (RFC 9457) is the single HTTP error contract; enable `spring.mvc.problemdetails.enabled=true`.
- Throw `BusinessException` with a constant of the error catalogue of the module, NEVER a plain `RuntimeException` or one exception class per failure.
- The catalogue is an enum per module that implements a shared `ErrorCode`: each constant has a neutral type (`NOT_FOUND`, `CONFLICT`) and a message, without HTTP. Add a type when a constant needs it.
- One shared `@RestControllerAdvice` maps the type to the status, with a `switch` without `default`, and adds the name of the constant to the `ProblemDetail` as `code`, so the client can tell two errors with the same status apart.
- The same advice logs any other exception and returns a 500 without its message.

### OpenAPI
- Generate the specification from the code with springdoc; never write it by hand.
- Put every OpenAPI annotation in an interface, `{Controller}Doc`, that the controller implements; Spring mappings and parameter annotations stay in the controller.
- Write only what springdoc cannot infer: `operationId` with the name of the endpoint constant, a `summary`, a `description` when it adds a business rule, and one `@ApiResponse` per business error with its code as the description.
- Add the body of the errors, and the 400 of the endpoints with a request body, once for all in a `GlobalOperationCustomizer`; without it springdoc assigns the success schema to the errors.
- Enable the specification and Swagger UI only in local (`springdoc.api-docs.enabled`, `springdoc.swagger-ui.enabled`); both are on by default.

### Security model
- Pick ONE app-wide default and document it in the security configuration. NEVER stack two without an explicit, documented requirement.

| Token source | Approach |
|--------------|----------|
| An external identity provider issues JWTs | `oauth2ResourceServer()` |
| The application issues and validates its own JWTs | Custom JWT filter |

### Data classes and Lombok

| Type | Form |
|------|------|
| DTO, command, query, business model, event, value object | `record` |
| JPA entity | Class with `@Getter`; `@Setter` only on fields that accept any value at any time, and a method named after the action when the change has a rule (`consumeOne()`). NEVER `@Data`, whose `equals` and `toString` traverse the relationships |
| Use case, service, controller, client | `@RequiredArgsConstructor` with `final` fields, never field injection; `@Slf4j` when it logs |

- Declare a generated id as a plain field, without `@Nullable`, and receive it as one more constructor parameter; a constructor that leaves it out does not pass NullAway.
- Create objects with the constructor: a missing field does not compile.
- Add `@Builder(setterPrefix = "with")` only when the type has several optional fields, or several fields of the same type in a row that could be swapped. A builder compiles with a field missing, so mark each required field with `lombok.NonNull` and declare required numbers and booleans as wrappers (`Integer`, not `int`): the omission then fails in `build()`.

### Java idioms
- Check null with `isNull(x)` / `nonNull(x)`, statically imported from `java.util.Objects`; never `== null`, `!= null` or `!isNull(x)`.
- Use `Optional` only as a return type: never as a parameter, never `Optional.ofNullable(...)` to chain, never `Optional.get()`, never `Optional<List<T>>` (return an empty list).
- Use a stream to transform, filter, map or collect; a loop only for stateful logic or an early exit with side effects.

### Comments
- NEVER restate the code, repeat the signature or tell the history of the change.
- Comment only a reason the code cannot show (an external constraint, a third-party contract, a counterintuitive decision), in at most two lines, at the line it explains.
