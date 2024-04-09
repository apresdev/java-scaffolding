# Test

Module declaring test jars as compile-time dependencies, so that they are transitively added to the test classpath, when this 
module is added a test dependency.
This avoids having to explicitly declare all transitive dependencies, which can be quite annoying. For instance to use 
[`TestConfig`](../config/src/test/java/dev.apres.scaffolding/config/TestConfig.java), the following transitive dependencies are required, on top of 
the `dev.apres.common:config`:

* `dev.apres.common:serde.jackson.yaml:test-jar`
* `dev.apres.common:serde.jackson.yaml`
* `dev.apres.common:serde.jackson.common:test-jar`
* `dev.apres.common:serde.jackson.common`
* `dev.apres.common:serde.api:test-jar`
* `dev.apres.common:serde.api`
* `dev.apres.common:model.api:test-jar`
* `dev.apres.common:model.api`
* `dev.apres.common:core:test-jar`
* `dev.apres.common:core`
* `nl.jqno.equalsverifier:equalsverifier`
