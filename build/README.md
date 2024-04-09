# Maven build

This module contains:

* the configuration for [CheckStyle](https://checkstyle.org/), [PMD](https://pmd.github.io/) and [SpotBugs](https://spotbugs.github.io/)
  under [analysis](analysis). Those are defined as Java resources so that they can be package in a JAR and referenced as a dependency in the Maven
  plugin configuration.
* a simple re-usable assembly configuration file to package all JARs and scripts needed to deploy an application under [assembly](assembly)
* a top-level [Maven POM file](project/pom.xml) that projects can inherit configuring:
  * The [maven build-helper plugin](https://www.mojohaus.org/build-helper-maven-plugin/) to configure the `src/it/java` folder as a test source
    folder, allowing to separate unit and integration tests
  * The [Jacoco plugin](https://www.jacoco.org/jacoco/trunk/doc/maven.html) for test code coverage, combining results from both unit and integration
    tests. The coverage thresholds are defined by the `lvz.coverage.*` properties, that each project can override as needed:
    * `lvz.coverage.line` defines the line coverage threshold, `0.95` by default
    * `lvz.coverage.branch` defines the branch coverage threshold, `0.90` by default
    * `lvz.coverage.missed` defines the number of classes that can be missed be tests, `0` by default
    * `lvz.coverage.fail` controls whether the build should fail if the coverage threshold are not met, which is `true` by default, inherited from
      the `lvz.analysis.fail` property
    * `lvz.coverage.skip` controls whether the coverage plugin should be skipped, `false` by default, inherited from the `lvz.analysis.skip` property
  * The [Surefire](https://maven.apache.org/surefire/maven-surefire-plugin/) and [Failsafe](https://maven.apache.org/surefire/maven-failsafe-plugin/)
    maven plugin for unit and integration tests respectively. They share common configuration controlled by the `lvz.test.*` properties, but
    plugin-specific properties can also be modified with the `surefire.*` and `failsafe.*` properties. See the POM file for more details. The main
    properties are:
    * `lvz.test.forks` defines the number of forks (JVM) to use to run tests, `1` by default. Note that more forks doesn't always lead to faster
      tests, even on machines with lots of resources available. When changing this, always make sure that it has the desired impact
    * `lvz.test.rerun` defines how many times tests can be re-run to account for flaky test, by default `0` (tests are not re-run)
    * `lvz.test.timeout.sec` defines the timeout for each fork in seconds, by default `60`
    * `lvz.test.args` defines the additional command line arguments that should be passed to the JVM, none by default
    * `lvz.test.heap.mb` defines the memory to allocate to the JVM to run the tests in MB, `1024` by default
    * `lvz.test.ignore` controls whether test failures should fail the build, `false` by default (a failure will fail the build)
    * `lvz.test.skip` controls whether running the tests should be skipped, with `lvz.test.unit.skip` and `lvz.test.int.skip` to control unit and
      integration tests separately
    * `lvz.test.none.fail` controls whether the build should fail if there are no tests, `true` by default inherited from `lvz.analysis.fail`
  * The [Spotbugs plugin](https://spotbugs.github.io/spotbugs-maven-plugin/), using the rules defined in the [analysis](analysis) module. The plugin
    can be skipped by setting `spotbugs.skip` or results ignored with `spotbugs.fail`, both inherited from `lvz.analysis.skip`
    and `lvz. analysis.fail` properties respectively
  * The [PMD plugin](https://maven.apache.org/plugins/maven-pmd-plugin/), using the rules defined in the [analysis](analysis) module. There is a
    different configuration files for test code, more lenient. The plugin can be skipped using `pmd.skip` or results ignored with `pmd.fail`, both
    inherited from `lvz.analysis.skip`
    and `lvz. analysis.fail` properties respectively
  * The [CheckStyle plugin](https://maven.apache.org/plugins/maven-checkstyle-plugin/), using the rules defined in the [analysis](analysis) module.
    The plugin can be skipped using `checkstyle.skip` or results ignored with `checkstyle.fail`, both inherited from `lvz.analysis.skip`
    and `lvz. analysis.fail` properties respectively
  * The [source plugin](https://maven.apache.org/plugins/maven-source-plugin/) to generate a JAR for the source code, including test sources
  * The [dependency plugin](https://maven.apache.org/plugins/maven-dependency-plugin/) to ignore some unused declared or used undeclared dependencies
    that are irrelevant
  * The [assembly plugin](https://maven.apache.org/plugins/maven-assembly-plugin/) to generate a binary from all the dependencies of the module, along
    with scripts using the assembly descriptor defined in the [assembly](assembly) module. The execution of the plugin is skipped by default, as most
    modules don't require the creation of a binary, other than a JAR file. Deployable modules should enable the plugin by overriding the
    `lvz.assembly.skip` property
  * It also defines profiles to simplify ignoring the results of static code analysis, while still showing the results. Given the plugin
    configuration, it can be done by adding `-Dlvz.analysis.fail=false` to the command line, which is simplified to `-Dlvz.analysis.ignore` with a
    profile. There are 4 profiles defined:
    * `lvz.analysis.ignore`, which will set `lvz.analysis.fail` to `false` and `lvz.test.ignore` to `true` (results of static code analysis or tests
      won't fail the build)
    * `lvz.test.ignore`, which will set `lvz.test.none.fail` to `false` to ignore failing tests, or no tests at all
    * `lvz.dependency.ignore`, which will set `lvz.dependency.fail` to `false` to ignore dependency issues
    * `lvz.coverage.ignore`, which will set `lvz.coverage.fail` to `false` to ignore coverage thresholds

Note that this POM file, itself inherit the [top-level POM](../pom.xml) file, which also configures:

* The [enforcer plugin](https://maven.apache.org/enforcer/maven-enforcer-plugin/), which can be skipped with `lvz.enforcer.skip`, making sure that:
  * The proper Java version is used based on the `lvz.java.version` property (17 by default)
  * The proper Maven version is used based on the `maven.version` property
  * There are no duplicated dependencies
  * Dependencies converge (all modules use the same version of a 3rd party library)
  * Modules in a multi-module projects all reference their parent POM properly and use the same version
  * All dependencies resolve to a version equal or higher to all transitive dependencies (if multiple libraries depends on different versions of the
    same libraries, then it should explicitly be declared in the project with a version equal or higher to the higher version of the 2)
  * All plugins have an explicit version declared
  * Classes are not duplicated in different JARs
  * Dependencies are compiled with a version of Java lower or equals to the Java version of the project
  * Dependencies are not circular
* The [sortpom plugin](https://github.com/Ekryd/sortpom) to enforce ordering of tags in POM files, which by default will fail the build if ordering is
  nor respected. The behaviour can be controlled with `lvz.pom.fail` by setting it to `Warn`, which is defined based on the value of the
  `lvz.analysis.fail` and `lvz.analysis.ignore` properties
* The [compiler plugin](https://maven.apache.org/plugins/maven-compiler-plugin/) controlling the Java version of the source and byte code. It also
  controls whether warnings are shown with the `javac.warnings` property and can pass additional arguments with the `lvz.javac.args` property.
* The [JAR plugin](https://maven.apache.org/plugins/maven-jar-plugin/) to add `X-Build-Number`,  `X-Build-Time` and `X-Build-Revision` to the JAR's
  manifest, controlled by the `lvz.build.number`, `lvz.build.time` and `lvz.build.revision` properties that the build system should set. It also makes
  sure a JAR is created for test code.
* The [dependency plugin](https://maven.apache.org/plugins/maven-dependency-plugin/) to make sure that all dependencies declared are actually used and
  that all used dependencies are declared. With all the transitive dependencies, it is easy to start using classes from a different package than the
  one intended. This makes sure that every usage is explicit.

> **Note** that the enforcer plugin in a multi-module project will always fail when running the build for a single module or resuming the build from a
> module using `-rf` or `-pl`. Adding `-Dlvz.enforcer.skip` to the command line is necessary in those cases.

## Bootstrapping a new project

To bootstrap a new project using the parent POM file:

* Create a new POM file declaring the parent POM
  ```xml
    <parent>
      <groupId>io.lavyzon.commons</groupId>
      <artifactId>pom</artifactId>
      <version>1.0.0-SNAPSHOT</version>
    </parent>
  ```
* Declare the version of the java commons libraries to use by defining the `lvz.commons.version`. This should match the version of the parent POM,
  unfortunately it is not possible to use the property in the parent POM declaration. This is needed to properly reference the analysis and assembly
  resources used by some plugins, along with the BOM referencing all modules

> **TODO** archetypes
