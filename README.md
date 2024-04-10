# Java common libraries and tools

This project aims at providing everything a developer needs to write high performance production-quality applications, that can be maintained,
monitored and debugged.

It provides a set of modules that can be used as libraries to facilitate certain of aspect of development. Or it can be used as a framework if the
concepts used in this code based are a good fit for the application.

This is an opinionated code base, with choices that not everybody will agree with. If you don't, you don't have to use it! But if you agree, or are
inclined to try it, this can greatly accelerate writing applications, by focusing on the business logic, knowing that the rest is taken care of.

This was initially started after growing frustrations with [Spring](https://spring.io/), which over time became too cumbersome to work with. It is
similar to [Dropwizard](https://www.dropwizard.io/) in many ways but is not restricted to RESTful applications.

## Concepts

### Model objects and serialization

Model objects, or data classes, should be immutable. Working with mutable objects eventually leads to all sorts of issues, especially in
high-throughput, multi-threaded applications. And once they start occurring in production, they are usually very hard to debug. Using immutable
objects may seem confusing and cumbersome at first, but one quickly gets used to it, and then eventually becomes natural, and more importantly you
never have to worry about whether the data might change.

Model objects should also be easily serializable (and deserializable). Data is meant to be used and shared, either in a streaming pipeline or a
RESTful application. Serialization and deserialization should be free or almost free to the developer. One should never have to think about it most of
the time, and know that it will just work.

To that end we're using the [Immutables](https://immutables.github.io/) library for our model objects, which integrates well
with [Jackson](https://github.com/FasterXML/jackson), a well established and performant Java serialization library.

Even though `Immutables` integrates well with `Jackson`, it still requires to add the right annotations, and more importantly requires to use the
immutable implementation class when deserialization, which may not always be convenient or possible. We provide additional abstractions around
`Immutables` and `Jackson` to make the integration more seamless. See [model](commons/model) and [serde](commons/serde) for more details.

### Dependency Injection

Dependency injection should be simple, flexible and more importantly should never fail when deploying something in production because of a
mis-configuration. If a service is not provided, the build should fail.

[Dagger](https://dagger.dev/) is a performant dependency injection library for Java, that resolves dependencies at compile. You can never ship code
with missing dependencies!

See [app](commons/app) for more details on how to bootstrap an application using Dagger for dependency injection.

## REST

Exposing REST APIs in Java requires more work than it should. There are lots of libraries and frameworks available implementing JAX-RS, but they all
still require a significant amount of time to properly configure and integrate with existing code base. It's usually easy to get started, but less so
to integrate with existing code and maintain over time.

One example is [Jersey](https://eclipse-ee4j.github.io/jersey.github.io/documentation/latest31x/index.html), probably the most used JAX-RS
implementation, however it relies on HK2 for dependency injection, good luck if you're using anything else! It also still requires to figure
out how to integrate with a servlet container, which needs to be done right.

There are libraries like [Javalin](https://javalin.io/) providing a much simpler way to configure REST endpoints, however it is not a JAX-RS 
implementation. Although it comes with sane defaults that are easy to override, it still requires to take time to implement common logic for all 
endpoints.

We're trying to make it easier, by providing boilerplate code to expose REST APIs, while still using Dagger for dependency injection. 

See [rest](commons/rest) for more details.

## Debugging

Debugging and traceability should always be a concern when writing code, but when deep in business logic it's not always top of mind. That's why, as
much as possible libraries or frameworks should help with those concerns.

There are a few ways this project helps with debugging:

- Where possible, it integrates with [Open Telemetry](https://opentelemetry.io/). For instances when making an HTTP request, using the HTTP client
  provided, the traceID will be propagated if there is one, or one will be created.
- A thread-local context is statically available anywhere in the code, with helpers to add debug data, which can then be surfaced to the user of a
  REST API for instance. See [core](commons/core) for more details.
-

## Maven

[Maven](https://maven.apache.org/) is painful and annoying at times, but it's still the best way to build Java code. By following good practices and
sharing common configuration in parent POMs, it is manageable even for developers with little or no experience, provided there is at least one expert
in the team.

This project provides a parent POM that projects can inherit configuring the most common plugin with overridable behaviour through properties, so that
child projects should only have to deal with their dependencies. See [build](build) for more details and [Maven best practices](build/maven.md)
followed in this project.

## Tests

Code should be well tested, both with unit and integration tests.

We use Google's [Truth](https://github.com/google/truth) library for assertions, [Mockito](https://site.mockito.org/) for mocking and
[Testcontainers](https://java.testcontainers.org/) to set up integration tests.

See [core](commons/core) for more details on how we try to make unit testing a little easier and [test](commons/test) for integration tests. **TODO**

## Project structure

* [third-party](third-party) is simply a Bill Of Material (BOM) of all the 3rd party libraries used in the project. It combines them all in a single
  POM file so it's easier to maintain
* [build](build) provides everything needed to properly build the Java project, as well as any project inheriting the [parent POM]
  (build/project/pom.xml). Among other things, it configured Maven to enforce certain things like code coverage, dependency convergence, as well
  static code analysis using CheckStyle, PMD and SpotBugs
* [commons](commons) provides libraries that could be used by any Java Project, even if some of the choices made here like using Dagger for dependency
  injections are not used.
  * [core](commons/core) is a utility library that all other modules, similar to how [Guava](https://github.com/google/guava) is widely used in the
    rest of the code
  * [model](commons/model) provides an extension to the [Immutables](https://immutables.github.io/) library to avoid some repetition and easier
    integration with other modules in this project
  * [serde](commons/serde) provides a generic serialization and deserialization API, along with an implementation
    using [Jackson](https://github.com/FasterXML/jackson), that integrates well the way we use the Immutables library for model objects
  * [logging](commons/logging) provides helpers to abstract the configuration of the logging framework, and an implementation
    using [Log4j2](https://logging.apache.org/log4j/2.x/). All logging in the project is done through [SLF4J](https://www.slf4j.org/). It also
    provides an aspect to help log the invocation of a method and its result (or failure).
  * [monitoring](commons/monitoring) provides utilities to help with using [Micrometer](https://micrometer.io/) for metrics, along with an aspect to
    simplify emitting metrics.
  * [config](commons/config) provides a way to load YAML configuration files in POJOs, which can then be injected via dependency injection.
    Configuration files can be combined, with rules to merge or override values, and properties can be referenced within the YAML files using
    the `${property}` notation
  * [REST](commons/rest) provides the glue needed to expose REST APIs with
    [Jersey](https://eclipse-ee4j.github.io/jersey.github.io/documentation/latest31x/index.html), [Jetty](https://eclipse.dev/jetty/)
    and [Dagger](https://dagger.dev/)
  * [HTTP](commons/http) provides a fluent API to make HTTP requests, along with an implementation using [OKHTTP](https://square.github.io/okhttp/)
  * [cache](commons/cache) provides a simple API for a cache, along with an in-process implementation
    using [Guava's cache](https://github.com/google/guava/wiki/CachesExplained) and a distributed cache implementation
    using [Redis](https://redis.io/)
  * [app](commons/app) provides the helpers needed to bootstrap a REST, CLI or streaming application
  * [bom](commons/bom) declares all the modules in this project for other projects to import in their POM file
* [archetypes](archetypes) publishes Maven archetypes to bootstrap new projects
* [examples](examples) contains examples for different features of the project

TODO:

* log/monitoring aspects
* context
* aspect
* archetypes
* rest / auth
* http client
* examples
* integration test
* redis cache
* kafka logs
* kafka metrics
* JSON schema
* Open API test harness
* Open API spec generation?
* generate markdown doc from javadoc or something to avoid duplication between javadoc and readme?
* retry/backoff logic
* hierarchical content manager?
* config from URL as content?

* `git-commit-id-plugin` maven plugin to generate `git.properties` with git info, rather than passing it to command line
* use `@ParametersAreNonnullByDefault` instead of adding `Nonnull` everywhere
