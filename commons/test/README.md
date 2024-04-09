# Test

Module declaring test jars as compile-time dependencies, so that they are transitively added to the test classpath, when this 
module is added a test dependency.
This avoids having to explicitly declare all transitive dependencies, which can be quite annoying. For instance to use 
[`TestConfig`](../config/src/test/java/io/lavyzon/commons/config/TestConfig.java), the following transitive dependencies are required, on top of 
the `io.lavyzon.common:config`:

* `io.lavyzon.common:serde.jackson.yaml:test-jar`
* `io.lavyzon.common:serde.jackson.yaml`
* `io.lavyzon.common:serde.jackson.common:test-jar`
* `io.lavyzon.common:serde.jackson.common`
* `io.lavyzon.common:serde.api:test-jar`
* `io.lavyzon.common:serde.api`
* `io.lavyzon.common:model.api:test-jar`
* `io.lavyzon.common:model.api`
* `io.lavyzon.common:core:test-jar`
* `io.lavyzon.common:core`
* `nl.jqno.equalsverifier:equalsverifier`
