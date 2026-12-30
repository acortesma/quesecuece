---
name: spring-boot-design
description: "Guides how Spring Boot production code behaves and reads: use case shape, transactional scope, error contract, security model, adapter responsibilities, OpenAPI documentation, Lombok, Java idioms and comments. Use it whenever Java is written, changed or reviewed under src/main, even if the user does not mention architecture. Trigger: writing a use case, controller, listener or scheduled job, or deciding transactions, error handling, validation or security."
metadata:
  version: "1.1"
---

# Spring Boot Design

## Hard Rules

### Use case
- One public entry point, `execute(...)`, whatever the operation.
- `execute()` order: load the state that validation needs → one `validate(...)` → business steps in private methods named after each step.
- Return application results, NEVER transport DTOs, so a REST endpoint and a message listener can share the use case.

### Validation
- Place each check by what it needs, and never repeat it in another place:

| Check | Place |
|-------|-------|
| Shape of the input: required, length, format | Bean Validation annotations on the request, with `@Valid` in the controller |
| Always true for a type, state changes included | Constructor and methods of the entity or value object |
| Needs stored data or another object | `validate(...)` of the use case |

- Throw on the first failure in the type and in `validate()`.

### Transactions
- `@Transactional` lives on use cases, never on controllers.
- NEVER rely on same-class `@Transactional` calls: Spring proxies do not intercept them.
- `@Transactional(readOnly = true)` for reads, `@Transactional` for writes, none without database access.

### Inbound adapters
- Controllers, message listeners and scheduled jobs translate the input, delegate to exactly ONE use case and translate its result. NEVER business logic, and NEVER a direct call to an application service or a repository.
- No `try/catch` in a controller: let the exception reach the error handler.
- An endpoint without response payload returns `ResponseEntity<Void>`.

### Error contract
- `ProblemDetail` (RFC 9457) is the single HTTP error contract; enable `spring.mvc.problemdetails.enabled=true`.
- Throw a business exception named after the failure, NEVER a plain `RuntimeException`; map it to its status in the `@RestControllerAdvice` of the module that owns it. An advice for the whole application would depend on the internals of every module.

### OpenAPI
- Generate the specification from the code with springdoc; never write it by hand.
- Put every OpenAPI annotation in an interface, `{Controller}Doc`, that the controller implements; Spring mappings and parameter annotations stay in the controller.
- Document what the code does not show: the purpose of the endpoint and each error it returns. Declare the content of every error as `ProblemDetail`; without it springdoc assigns the success schema.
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
| DTO, command, query, result, event, value object | `record` |
| JPA entity | Class with `@Getter`, and `@Setter` only on the fields that change; NEVER `@Data`, whose `equals` and `toString` traverse the relationships |
| Use case, service, controller, client | `@RequiredArgsConstructor` with `final` fields, never field injection; `@Slf4j` when it logs |

- Create objects with the constructor: a missing field does not compile.
- Add `@Builder(setterPrefix = "with")` only when the type has several optional fields, or several fields of the same type in a row that could be swapped. A builder compiles with a field missing, so mark each required field with `lombok.NonNull` and declare required numbers and booleans as wrappers (`Integer`, not `int`): the omission then fails in `build()`.

### Java idioms
- Check null with `isNull(x)` / `nonNull(x)`, statically imported from `java.util.Objects`; never `== null`, `!= null` or `!isNull(x)`.
- Use `Optional` only as a return type: never as a parameter, never `Optional.ofNullable(...)` to chain, never `Optional.get()`, never `Optional<List<T>>` (return an empty list).
- Use a stream to transform, filter, map or collect; a loop only for stateful logic or an early exit with side effects.

### Comments
- NEVER restate the code, repeat the signature or tell the history of the change.
- Comment only a reason the code cannot show (an external constraint, a third-party contract, a counterintuitive decision), in at most two lines, at the line it explains.
