This tests multiple different scenarios for the Table source processor.

It tests all table actions, `LIST`, `CREATE`, `RETRIEVE`, `UPDATE`, `DELETE`, and `UPSERT`, including:
- Route generation in the dagger module
- Handler generation in the Endpoint
- Model generation for Input and Output entities, including:
  - Complex model semantics, such as:
    - Inner objects
    - Referenced objects
    - Nested Reference objects
    - Field semantics:
      - Array fields
      - ReadOnly fields
      - Calculated fields
      - Sensitive fields
- Model generators
- Integration tests
