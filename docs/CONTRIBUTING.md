# Contributing

General rules: [coding-conventions](https://github.com/voomdoon/coding-conventions) (TDD, DRY, descriptive names, every `TODO` references an issue).

## Architecture

- `model` holds the data and its rules, `service` the behavior, `view` only what is needed for display.
- `cli` builds the only JAR and delegates to the GUI.
- Dates and hours are UTC. Conversion to a time zone happens only for display and statistics.
- Code that needs the current time gets a `java.time.Clock` injected.
- New modules use a released parent where one exists.

## JavaDoc

- Every tag has a description.
- Refer to types and members with `{@link}`.

## Tests

- Names: `testMethod`, `testMethod_case`, `testMethod_error_ExceptionType_case`.
- Arrange, act and assert are separated by blank lines, the act is not part of the assertion.
- One aspect per test.
