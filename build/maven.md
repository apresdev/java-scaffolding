# Maven guidelines

Here are the guidelines followed in this project for Maven POM files:

- Order the tags within a POM in a consistent way, for instance
  the [recommended order](https://maven.apache.org/developers/conventions/code.html#pom-code-convention) by the Maven project itself. This project
  uses the [sortpom](https://github.com/Ekryd/sortpom) to enforce ordering in POM files
- Use a Bill Of Material (BOM) POM to list 3rd party dependencies. This centralizes all dependencies and makes it easier to manage. If not a BOM,
  it should at least be centralized in a top-level POM file. This avoids potentially declaring multiple times the same dependency with different
  versions
- In any case, dependencies should always be declared with their version in the `dependencyManagement` section, and preferably with a property for
  the version to make it easier to maintain
- In multi-module projects, top-level POM files should always declare all their child modules in the `dependencyManagement` section, so that the
  parent POM can be imported as a dependency in other modules. If a top-level module `parent` as `child1` and `child2` modules, then the
  `dependencyManagement` section should contain
  ```xml
    <dependencyManagement>
      <dependencies>
        <dependency>
          <groupId>${project.groupId}</groupId>
          <artifactId>child1</artifactId>
          <version>${project.version}</version>
        </dependency>
        <dependency>
          <groupId>${project.groupId}</groupId>
          <artifactId>child2</artifactId>
          <version>${project.version}</version>
        </dependency>
      </dependencies>
    </dependencyManagement>
  ```
  This then allows other modules to simply import the parent POM to use `child1` or `child2` rather than having to reference them individually:
  ```xml
    <dependencyManagement>
      <dependencies>
        <dependency>
          <groupId>${project.groupId}</groupId>
          <artifactId>parent</artifactId>
          <version>${project.version}</version>
          <scope>import</scope>
          <type>pom</type>
        </dependency>
      </dependencies>
    </dependencyManagement>
  ```
- Within the `dependencies` section, try to order dependency by declaring first dependency from the same project, then 3rd party dependencies from
  the most generic to the most specific. This is subjective, but at a high level the idea is to declare common libraries like Guava or Apache
  Commons first and keep for last implementation-specific libraries like a JDBC driver, JAX-RS implementation... This helps in quickly identifying
  the dependencies of a module. Also keep `test` dependencies separate from `compile` or `runtime` dependencies, usually at the end. Test
  dependencies should also be ordered from generic to specific
- Use the [Maven Wrapper](https://maven.apache.org/wrapper/) to avoid maven versioning issues. If you're used to using `mvn` rather than `./mvnw`
  you can simply add an alias to your Bash profile to keep using `mvn`: `alias mvn=./mvnw` or something similar.

The Maven output can be quite verbose, especially in large multi-module projects. To make it easier to identify relevant output, one can use `awk`
to filter out 'noise' with:

```shell
alias mvn='./mvnw -Dstyle.color=always'

# Adds a timestamp in front of every line to help track time taken or just if the build is stuck
function ts() {
  while IFS= read -r line; do printf '[%s] %s\n' "$(date '+%H:%M:%S')" "$line"; done
}

# Wrapper Maven command to filter the output
function mvnl() {
  mvn $* 2>&1 | ts | awk -f "${HOME}/.mvn.awk"
}
```

With `.mvn.awk`:

```shell
(\
  /ERROR/ ||
  /WARNING/ ||
  /WARN/ ||
  /PMD Failure/ ||
  /SUCCESS/ ||
  /--< / ||
  /Running .+IntegrationTest/ ||
  /Tests run: [0-9]+,/ ||
  /Total time:/ ||
) && !(\
  /Not executing aspectJ compiler/ ||
  /No sources found skipping aspectJ compile/\
)
```

Adjust the filtering based on your needs and project. This will show the header line for each module, test results, and build summary, along with
any error or warning.
