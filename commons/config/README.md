# Config

This module provides base configuration model objects and logic to load them from configuration files so that they can be injected where needed as
Java model objects, without ever needing to reference a property by its name, which can be error-prone and annoying.

Applications should define a top-level [`AppConfig`](src/main/java/dev.apres.scaffolding/config/AppConfig.java), with all the configuration needed, which
can be as simple or as complex as needed. The top-level configuration may have properties that are themselves nested
[`Config`](src/main/java/dev.apres.scaffolding/config/Config.java) model objects.

Then by adding the [`ConfigModule`](src/main/java/dev.apres.scaffolding/config/manager/ConfigModule.java) to the Dagger graph, invoking `config()` on
the [`ConfigManager`](src/main/java/dev.apres.scaffolding/config/manager/ConfigManager.java) will provide the top-level configuration model object
deserialized from the `config.yaml` file.

The configuration file name can be controlled with the `ast.config` system property. There can also be "override" configuration files specified as a
comma-separated list under the `ast.config.override` system property. The override files are optional, and the config manager will not fail if one or
all of the override files cannot be found.

Configuration files will first be deserialized into a temporary structure that will:

* look for other configuration files to load listed under the `include` or `includes` property, which can be defined as a comma-separated list, or an
  actual list
* merge all configuration using the `AppendMergeStrategy`, see [merge](../core/README.md#Merge)
* resolve all references in the configuration using the `${property:default}` notation, see [resolvers](../core/README.md#Resolvers). Resolution is
  recursive and will actually happen twice:
  * first against the properties found in the temporary structure
  * then against the properties found once the config is converted to the target Java model object. This means that if the model objects define
    default values, those can still be referenced in the configuration files. And, although not recommended, default values defined in Java may also
    reference another property

Configuration files can either be a resource in the classpath, or a file on the file system.

Before loading the configuration, the following system properties are set, using the information found in the JAR of the top-level `AppConfig`
provided (see [version](../core/README.md#Version)). Those can be referenced in other parts of the configuration as needed:

* `X-Build-Semver`: the version provided by the `Implementation-Version` manifest attribute
* `X-Build-Number`: the build number provided by the `X-Build-Number` manifest attribute
* `X-Build-Time`: the build time provided by the `X-Build-Time` manifest attribute
* `X-Build-Revision`: the build revision provided by the `X-Build-Revision` manifest attribute
* `X-Build-Version`: the full version string provided by the `Version` object


The base `Config` model object doesn't define any properties, however it extends:

* `PropertyBasedObject`, meaning that any property can be accessed by its name, provided that implementation use the `@Model` annotation
* `Publisher`, meaning that services can subscribe to changes to the configuration. When modifying the config through `ConfigManager#update`, a
  [`ConfigChangedEvent`](src/main/java/dev.apres.scaffolding/config/ConfigChangedEvent.java) will be published to all subscribers with the new
  configuration object, and the list of properties that were updated

The `AppConfig`, expects a few properties that all applications should define:

* `process`: the name of the running process, which can be useful for metrics, or other monitoring tools
* `server`: the name of the server where the process is running, which can also be useful for monitoring
* `variables`: simply a map of variables, which may be empty. Variables can be used to define shared properties between different parts of the
  configuration
* `system`: which provides access to the system properties, and reference them in other parts of the configuration, and also allows users to define
  additional system properties that will be set after the configuration is loaded
* `env`: which simply provides access to the environment variables so that they can be referenced in other parts of the configuration
* `identifier`: a computed value that provides a somewhat unique identifier for the instance of the process using the `process`, `server` and time
  when the value is computed.

If Java configuration objects use the `@Model` annotation, then they can easily include a `UnitQuantity` (see [merge](../core/README.md#Units)),
without having to worry about deserialization. The model generator will generate a deserializer so that something like `1 day` will be deserialized in
the right `UnitQuantity` object.
