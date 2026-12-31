---
name: spring-boot-testing
description: "Defines how Java and Spring Boot tests are named, layered, prepared and asserted: unit, slice and Testcontainers tests, mocks, test data mothers with builders, and Maven runners. Use it whenever a *Test.java or *TestIT.java is written, changed, reviewed or debugged, even if the user only asks for the production code. Trigger: writing, editing, reviewing or debugging a Java test, or preparing test data."
metadata:
  version: "1.1"
---

# Spring Boot Testing

## Hard Rules

### Naming and runner
- Suffix by Maven runner, not by layer: `*Test` (Surefire, `mvn test`) for every test without external infrastructure, slices included; `*TestIT` (Failsafe, `mvn verify`) only when the test starts Testcontainers or other external infrastructure.
- Test class in the mirrored package of the production class, under `src/test/java`.
- Test method: `try[Action]_when[Case]_then[Result]`, e.g. `tryCancel_whenOrderIsShipped_thenThrowOrderNotCancellable`.
- `@DisplayName` only at class level, `"<ClassUnderTest> Tests"`; NEVER on methods (exception: `@ParameterizedTest` name templates).

### Layer

| Under test | Test |
|---|---|
| Entity, value object, state machine | Plain JUnit: no Spring, no mocks |
| Use case, service | `@ExtendWith(MockitoExtension.class)`, `@Mock` collaborators, class under test with `@InjectMocks` |
| Controller | `@WebMvcTest`, with `@MockitoBean` for its use cases and `@Import` of its API mapper |
| HTTP client | `@RestClientTest` with the real client configuration |
| Repository query | `@DataJpaTest` on Testcontainers → `*TestIT` |
| Use case that recovers from a duplicate insert | `@SpringBootTest` on Testcontainers, with several simultaneous calls that must return the same record → `*TestIT` |

- Spring Boot 4 ships each slice in its own starter and package: `spring-boot-starter-{webmvc,data-jpa,restclient}-test`, `org.springframework.boot.{webmvc,data.jpa,restclient}.test.autoconfigure`.

### Mocks
- Mock repositories, outbound clients and collaborating services. NEVER mock entities, DTOs, value objects, mappers or the JSON mapper; inject a real mapper with `@Spy`.
- Spring test doubles: `@MockitoBean`, NEVER `@MockBean`.

### Test data
- Prepare a domain object through its mother, `{Type}Mother`, when it takes more than one line or a second test needs it; create commands, queries and one-line values directly. In the mother, a static method per business state, named as the reader would say it (`anOpenOrder()`, `aShippedOrder()`), returns a builder with valid data.
- In the test, set with `with{Field}(...)` only the values that the case is about, then `build()`; read any other expected value back from the object.
- The mother decides the state, the builder adjusts the details: add a method to the mother for a new state, never a chain of `with` calls that every test repeats.
- Default values are fixed, NEVER random.
- `build()` uses the constructor or factory of the type, so an invalid object cannot be prepared.
- Return the builder of the type when it has one; otherwise write it inside the mother and add a `with` method only when a test uses it.
- Place the mother under `src/test/java`, in the package of the type. Example: [`references/test-data.md`](references/test-data.md).

### Assertions
- AssertJ, exceptions included: `assertThatThrownBy(...)` with `.extracting("code").isEqualTo(...)` for a business error.
- Write the URL as a literal in controller tests, NEVER the endpoint constant: an accidental change of path must fail.
- Assert business content: exact lists (`containsExactly`), captured payloads, persisted state, call order. NEVER stop at `isNotNull()`, `hasSize()` or `verify(mock).method(any())`.
- Failure paths assert that nothing was persisted or emitted (`never()`, `verifyNoInteractions`).
- Never justify an assertion with a comment: the method name carries the case and the expected result.

### Repository
- Test only non-trivial queries (JPQL, native, projections); NEVER `findById` or trivial derived methods.
- Run them on the production database engine with Testcontainers and the real migrations; NEVER H2, `ddl-auto: create-drop` or a mocked database.
- Share one `@TestConfiguration` with a `@ServiceConnection` container across every `*TestIT`, so Spring caches the context; NEVER one container per class.

### Execution
- Up to 3 test properties inline (`properties = {...}`); more go to `src/test/resources/application-test.yml` with `@ActiveProfiles("test")`.
- Run the narrowest command: `mvn test -Dtest=X` or `mvn verify -Dit.test=X`. Run `mvn verify` before closing when a `*TestIT` changed.
