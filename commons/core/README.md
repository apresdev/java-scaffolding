# Java Scaffolding - Core

This is the core module of the Java Scaffolding project. All modules rely on it, and it can simply be used as a utility library if nothing else.

It tries to provide APIs and utilities to help write applications faster, in a more consistent way, with performance in mind, and overall higher
quality.

## Messages

Writing good error messages is important to help with debugging. When using a logging framework, like `slf4j`, we can easily parameterize messages to
provide as much context to the user as possible. However, for other messages that are not directly logged, we generally have no choice but to use
string concatenation, or a string builder, to provide all the required context.

We start by defining a simple [`Message`](src/main/java/dev.apres.scaffolding/message/Message.java) interface, that simply wraps a `String`. This allows
to have different implementations that eventually will all provide a string that can be logged or surfaced to a user.

Next we define a [`ParameterizedMessage`](src/main/java/dev.apres.scaffolding/message/ParameterizedMessage.java) interface that builds the message using
a `pattern` and a list of `parameters`. The pattern may contain placeholder using `{}`, like logging frameworks usually allow, that will be replaced
with the actual parameter value from the parameters list. The message is evaluated re-using the SLF4J `MessageFormatter`, which tested and maintained
with performance in mind.

> Note that the parameters can be provided wrapped in a `Supplier`, meaning that the evaluation can be delayed until the message is actually needed,
> or if the message is never used, evaluation never occurs, which could make a performance difference if the parameters require complex logic to be
> computed.

Then we provide a simple implementation with [`SimpleMessage`](src/main/java/dev.apres.scaffolding/message/SimpleMessage.java), which relies on the
Immutables library for the actual implementation.

```java
Message message = SimpleMessage.of("some message with a {}, and another one {}", "parameter","here");
```

There is also a [`Messages`](src/main/java/dev.apres.scaffolding/message/Messages.java) utility exposing a `format` method to directly format a message
with parameters, without having to instantiate a `Message`.

Finally, there is also a [`UserMessage`](src/main/java/dev.apres.scaffolding/message/UserMessage.java) interface, which defines 2 additional properties:
a `code` and a `reason`, where the `code` is a string uniquely identifying a branch of the code responsible for the message, and the
`reason` is a user-friendly message that can be surfaced to the user, with maybe less technical details that the raw message, which wouldn't make
sense to an end user (for instance without a stack trace).

```java
Message message = UserMessage.of("authz001", SimpleMessage.of("not authorized: {} is not an admin", "user1"), "Not Authorized");
```

> **TODO** i18n messages

## Parameterized exceptions

Re-using the message concept from above, we also define base runtime and checked exception using a `Message` object rather than a string to help
provide parameterized exception messages without having to use concatenation when writing error messages.

It also means that the parameters can be provided as a `Supplier`, avoiding evaluation of expensive parameters if the exception is never logged.

There is a base [`ParameterizedException`](src/main/java/dev.apres.scaffolding/exception/ParameterizedException.java) interface exposing the
`Message` and an abstract [`ParameterizedCheckedException`](src/main/java/dev.apres.scaffolding/exception/ParameterizedCheckedException.java) and
[`ParameterizedRuntimeException`](src/main/java/dev.apres.scaffolding/exception/ParameterizedRuntimeException.java) proving a base class to extend for
checked and runtime exceptions respectively. They both override the `getMessage()` method by providing the `Message#message()` value, or
`UserMessage#details()#message()` if the message is a `UserMessage`. The `getLocalizedMessage()` is also overridden but always providing
`Message#message()`.

And we also define 2 generic runtime exceptions:

- [`InvalidArgumentException`](src/main/java/dev.apres.scaffolding/exception/InvalidArgumentException.java) which can be used instead of the JDK's
  `IllegalArgumentException` or similar runtime exception when a user input, method parameter, ... is not what the code expects
- [`UnsupportedBranchException`](src/main/java/dev.apres.scaffolding/exception/UnsupportedBranchException.java) which can be used for branches of code
  that are not expected to be invoked, like a `default` branch of a `switch` statement when all cases have already been handled

Along with a test interface [`TestParameterizedException`](src/test/java/dev.apres.scaffolding/exception/TestParameterizedException.java) that can be
implemented by test classes for parameterized exception implementations. Most exceptions will simply re-define the constructors without additional
logic. In those cases the test class simply needs to implement that interface:

```java
class MyExceptionTest extends BaseTest implements TestParameterizedException {}
```

This will test both constructors, providing the code coverage needed to pass the configured Jacoco thresholds.

## Log aware singletons

Loggers should generally be declared as `static final` in each class, using the name of the class for the logger name:

```java
private static final Logger LOG = LoggerFactory.getLogger(MyClass.class);
```

This is a simple convention to follow, however in many cases, because of a copy/paste or inattention from the developer, the class used for the logger
doesn't match the class where it is declared. This can be caught by static code analysis, but requires an additional review cycle to get it right. To
try and limit the opportunities for mistakes, we provide a [`LogAwareSingleton`](src/main/java/dev.apres.scaffolding/log/LogAwareSingleton.java) base
class that exposes the logger through a `log()` method, removing the need to declare the logger in each class.

This can only be used for singleton, which only be instantiated once per JVM, as there is a good reason that loggers should be static and final, so
that they are only looked up once per class, avoiding performance bottleneck. If the class is a singleton, then it's ok to look it up when the
instance is created, since that will only happen once.

The constructor makes sure that classes are only instantiated once by keeping track of what was already instantiated and throwing an exception if
multiple instances are created. There may be edge cases where we know we will create only a few instances over the lifecycle of the JVM, where looking
up multiple times the same logger will not have a significant performance impact, for those cases, one can work around the verification in the
constructor by using the
`LogAwareSingleton#build` method to instantiate the object:

```java
    MyService service1 = LogAwareSingleton.build(() -> new MyService("instance1"));
    MyService service2 = LogAwareSingleton.build(() -> new MyService("instance2"));
```

Here the first instance could be created with going through the `build` wrapper, but the 2nd instance needs it, otherwise an exception would be
thrown.

`LogAwareSingleton` implements [`LogAware`](src/main/java/dev.apres.scaffolding/log/LogAware.java), which could be used for other purposes. It is where
the logger is exposed, along with shortcut methods to log at different levels, and signatures accepting a `Message`. Even though those methods are
declared in the interface and are public, they are meant to be used by implementing classes for their own log purposes. It is not meant for other
objects to use. The reason why it is defined in an interface and public is for convenience to access the logger of a service in an aspect for
instance, which avoids having to look it up over and over again.

## Registries

When processing data we often need to execute different logic depending on the input data, which often ends up requiring a `switch` statement, or a
bunch of `if`/`else`, or something similar, which works, but can quickly become difficult to maintain if there are more than a few branches. It also
means that everytime a new type of data is added, the code needs to be modified.

```java
void processPet(Pet pet) {
  if (pet instanceof Dog dog) {
    processDog(dog);
  } else if (pet instanceof Cat cat) {
    processCat(cat);
  } else {
    throw new RuntimeException("Unsupported pet " + pet)
  }
}
```

Another option to handle this is to rely on a hash map where the key is an identifier for the type of data, and the value is the implementation to
invoke to process that type of data, which could look something like:

```java
Map<String, PetProcessor> petProcessors = Map.of(
  Dog.class, new DogProcessor(),
  Cat.class, new CatProcessor()
);

void processPet(Pet pet) {
  PetProcessor processor = petProcessors.get(pet.getClass());
  if (processor == null) {
    throw new RuntimeException("Unsupported pet " + pet):
  }
  processor.process(pet);
}
```

This works, and if the map is injected with dependency injection, then the code never needs to change when support for new pets is added.

A [`Registry`](src/main/java/dev.apres.scaffolding/registry/Registry.java) is a wrapper around a hash map that helps support those use cases by:

- preventing setting multiple times the same key. A value is only expected to be registered once, if that's not the case it could mean that there is
  something wrong with the dependency injection, or that 2 processors claim to support the same type of object
- throwing an exception if the value is not found

There is also a [`ClassRegistry`](src/main/java/dev.apres.scaffolding/registry/ClassRegistry.java) where keys are `Class` and the lookup logic relies on
the class hierarchy to return values even for types that are not explicitly registered. The example above could be written as:

```java
// Dagger module where processors are declared
@Module
interface PetModule {

  @BindsIntoMap
  @ClassKey(Dog.class)
  PetProcessor bindDogProcessor(DogProcessor processor);

  @BindsIntoMap
  @ClassKey(Cat.class)
  PetProcessor bindCatProcessor(CatProcessor processor);

  @Binds
  PetProcessor bindPetProcessor(DelegatingPetProcessor processor);

}

class DelegatingPetProcessor implements PetProcessor {

  private final ClassRegistry<PetProcessor> petProcessorRegistry = new ClassRegistry("pet processors");

  @Inject
  DelegatingPetProcessor(Map<Class<?>, PetProcessor> petProcessors) {
    super();
    petProcessorRegistry.registerAll(petProcessors);
  }

  @Override
  void process(Pet pet) {
    petProcessorRegistry.find(pet).process(pet);
  }

}
```

Adding a new type of processor simply requires to declare it in the dagger module.

### Singleton registry

Although static code should be avoided as much as possible, it is not always possible or practical when working with 3rd party frameworks or
libraries. There are also cases where static code is just fine, and much better than injecting an instance of a utility everywhere.

There are cases where one needs a static reference to a bean managed by dependency injection, which should be avoided as much as possible, but again
it is sometimes not possible. Generally static singletons are declared `public static final` and can be accessed anywhere in the code, but if the
singleton is managed by dependency injection, this is not an option. It needs to first be injected in an instance, which can then make it available
statically. This means that it cannot be accessed statically from anywhere in the code, at least not until the singleton is registered. Depending on
how the application is initialized, the order in which the code is invoked, and where the singleton is needed, this could lead to cases where part of
the code tries to access a singleton before it has been injected and made available statically.

[`SingletonRegistry`](src/main/java/dev.apres.scaffolding/registry/SingletonRegistry.java) help provide consistent error messages when a static singleton
is accessed before it is registered, with
[`AtomicReferenceSingletonRegistry`](src/main/java/dev.apres.scaffolding/registry/AtomicReferenceSingletonRegistry.java) the default implementation based
on an `AtomicReference`.

```java
private static final SingletonRegistry<MySingleton> SINGLETON = new AtomicReferenceSingletonRegistry("my singleton");

@Inject
MyBean(MySingleton singleton) {
  super();
  SINGLETON.register(singleton);
}

public static MySingleton mySingleton() {
  return SINGLETON.get();
}
```

> **Again, this should only be used exceptionally, when there are no other choices. Most of the time, it is possible to change the code to not rely
> on static code.**

## Publisher / Subscriber

This module defines simple interfaces that can be used to create an in-memory publisher/subscriber network where subscribers registers themselves to
publishers, which will in-turn notify them when a new event occurs.

* The [`Publisher`](src/main/java/dev.apres.scaffolding/pubsub/Publisher.java) defines a `register` method accepting a subscriber.
* The [`Subscriber`](src/main/java/dev.apres.scaffolding/pubsub/Subscriber.java) defines a `onEvent` method accepting an
  [`Event`](src/main/java/dev.apres.scaffolding/pubsub/Event.java)
* When a publisher creates a new event, it must notify all registered subscribers.

There is also a [`BasePublisher`](src/main/java/dev.apres.scaffolding/pubsub/BasePublisher.java) that can be extended to keep track of the subscribers in
a thread-safe way and notify them when a new event is published, along with a
[`NotifyOnChangedValuePublisher`](src/main/java/dev.apres.scaffolding/pubsub/NotifyOnChangedValuePublisher.java) which simply keeps track of a
`value` and notifies subscribers when it is changed.

## Flags

We often need to control the behaviour of the code based on some condition, the presence or absence of something, ...
The [`Flags`](src/main/java/dev.apres.scaffolding/flags/Flags.java) interface simply provides a wrapper for a list of flags, check their presence, and
add or remove them. A `Set` would serve the same purpose, this just provide a simpler/cleaner interface just for this purpose.

[`EnumFlags`](src/main/java/dev.apres.scaffolding/flags/EnumFlags.java) is an implementation based on an `EnumSet` for flags controlled by an `enum`.
[`BitFlags`](src/main/java/dev.apres.scaffolding/flags/BitFlags.java) is an implementation based on bit manipulation. Users should carefully pick the
value of their flags (if flag1 is `1`, flag2 is `2` and flag3 is `3`, then setting flag3 will also set flag 1 and 2).

## Units

We often need to configure time durations or number of bytes in a specific unit (seconds, milliseconds, bytes, ...) that are not always user- friendly
and prone to errors. To allow users to provide units in a unit of choice, while still being able to easily convert to the unit expected by the system,
the [`UnitQuantity`](src/main/java/dev.apres.scaffolding/unit/UnitQuantity.java) can be usuful. It combines a value as a number, and a
[`Unit`](src/main/java/dev.apres.scaffolding/unit/Unit.java).

We provide an implementation for

* bytes with [`ByteUnit`](src/main/java/dev.apres.scaffolding/unit/ByteUnit.java), to express both byte quantities in the base 2 (`KiB`, `MiB`, ...)
  and base 10 systems (`KB`, `MB`, ...)
* durations with [`DurationUnit`](src/main/java/dev.apres.scaffolding/unit/DurationUnit.java)

```java
long durationInMs = UnitQuantity.parse("3 days", DurationUnit.class).convertTo(DurationUnit.MILLI).longValue();
```

Implementing new units is easily done using an enum implementing `Unit`:

```java
enum DistanceUnit implements Unit<DistanceUnit> {
  FOOT {
    @Override
    public String abbreviation() {
      return "ft";
    }

    @Override
    public String plural() {
      return "feet";
    }

    @Override
    public Number convertTo(DistanceUnit target) {
      return target == INCH ? 12 : 1;
    }
  },
  INCH {
    @Override
    public String abbreviation() {
      return "in";
    }

    @Override
    public String plural() {
      return "inches";
    }

    @Override
    public Number convertTo(DistanceUnit target) {
      return target == FOOT ? 1 / 12 : 1;
    }
  };
}
```

## Context

The [`Context`](src/main/java/dev/apres/scaffolding/context/Context.java) utility can be used to share static data within a thread.

It should be used for things that can't easily be passed as method parameters, or injected, like the authentication context.

The context can only contain simple data type that are immutable or can be copied into an immutable value.

Example:
```java
ContextData context = Context.get();
context.put("key", "value");
...
String value = context.get("key");
```

A default context can be configured, which will be used to initialize the context with `Context.configure(defaultContext)`.

A context can also be restored (to propagate data from one thread to another) with `Context.restore(context)`.

## I/O Suppliers

The [`InputStreamSupplier`](src/main/java/dev.apres.scaffolding/io/InputStreamSupplier.java) and
[`OutputStreamSupplier`](src/main/java/dev.apres.scaffolding/io/OutputStreamSupplier.java) interfaces provide a simple wrapper around an
`InputStream` and `OutputStream` with convenient methods to easily fully consume a stream or write to it. Those methods are not meant for performance
but really for convenience when the content is known to be small, can easily fit in memory and the operation is not in part of a time-sensitive
operation.

Combined with the [`IoSuppliers`](src/main/java/dev.apres.scaffolding/io/IoSuppliers.java) utility, which provides helpers to get a stream from a
`Path` or a `ResourceInfo`, wrapping any `IoException` into a runtime `InvalidArgumentException`, it provides a convenient way to get a stream without
having to worry about exceptions, and easily consume or produce to it:

```java
try (InputStreamSupplier input = IoSuppliers.input(Paths.get("file"))) {
  for (String line : input.readLines()) {
    // process line
  }
}
```

Similar code can be written using [Guava's I/O utilities](https://github.com/google/guava/wiki/IOExplained), the main difference being that Guava will
always close the stream after reading from it or writing to it. The input/output suppliers provided here will not close the streams, it is the
responsibility of the client. For cases where the stream should automatically be closed, using Guava's utilities is recommended.

## Lazy Reference

The [`LazyReference`](src/main/java/dev.apres.scaffolding/concurrent/LazyReference.java) interface is a wrapper around a `Supplier` that provides a value
computed exactly once, without incurring synchronization costs beyond the initial invocation to compute the value.

There are many ways to do this wrong in Java, see [double-checked locking](http://www.cs.umd.edu/~pugh/java/memoryModel/DoubleCheckedLocking.html).
This provides an implementation that can be re-used without having to worry about the synchronization issues.

## Properties

The [`Property`](src/main/java/dev.apres.scaffolding/property/Property.java) class helps deal with nested property names, using the dot-notation by
default, but the separator character can be specified.

When referencing properties, we usually use the dot-notation name of the property to access it (`db.url`), however if the properties are deserialized
into POJOs, or even a simple hash map, depending on how deserialization occurred, the value could only be accessible by first looking up `db`,
then `url` inside the database object. The `Property` wrapper around the name, along with
[`PropertyResolver`](src/main/java/dev.apres.scaffolding/property/PropertyResolver.java) help lookup property values regardless of how they are
represented in Java.

The `PropertyResolver` does this by relying either on POJOs implementing
[`PropertyBasedObject`](src/main/java/dev.apres.scaffolding/property/PropertyBasedObject.java) or on the data being in a `Map`, either as a flat map with
all properties, or a nested map, delegating the logic to
[`MapPropertyResolver`](src/main/java/dev.apres.scaffolding/property/MapPropertyResolver.java)].

`PropertyBasedObject` simply defines method to access (or update) a class member by its name, a simple implementation can be:

```java
record Database(String url, String username, String password) implements PropertyBasedObject<Database> {

  private static final String URL = "url";
  private static final String USERNAME = "username";
  private static final String PASSWORD = "password";

  @Nullable
  @Override
  public <V> V getTopLevel(@Nonnull String name) {
    return (V) switch (name) {
      case URL -> url();
      case USERNAME -> username();
      case PASSWORD -> password();
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    };
  }

  @Nonnull
  @Override
  public <V> Database withTopLevel(@Nonnull String name, @Nullable V value) {
    return switch (name) {
      case URL -> new Database((String) value, username, password);
      case USERNAME -> new Database(url, (String) value, password);
      case PASSWORD -> new Database(url, username, (String) value);
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    };
  }

  @Override
  public Set<String> propertyNames() {
    return Set.of(URL, USERNAME, PASSWORD);
  }

}
```

If we also define, the following:

```java
record Cache(String url, int maxSize) implements PropertyBasedObject<Cache> {

  private static final String URL = "url";
  private static final String MAX_SIZE = "maxSize";

  @Nullable
  @Override
  public <V> V getTopLevel(@Nonnull String name) {
    return (V) switch (name) {
      case URL -> url();
      case MAX_SIZE -> maxSize();
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    };
  }

  @Nonnull
  @Override
  public <V> Cache withTopLevel(@Nonnull String name, @Nullable V value) {
    return switch (name) {
      case URL -> new Cache((String) value, maxSize);
      case MAX_SIZE -> new Cache(url, (int) value);
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    };
  }

  @Override
  public Set<String> propertyNames() {
    return Set.of(URL, MAX_SIZE);
  }

}

record Config(Database db, Cache cache) implements PropertyBasedObject<Config> {

  private static final String DB = "db";
  private static final String CACHE = "cache";

  @Nullable
  @Override
  public <V> V getTopLevel(@Nonnull String name) {
    return (V) switch (name) {
      case DB -> db();
      case CACHE -> cache();
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    };
  }

  @Nonnull
  @Override
  public <V> Config withTopLevel(@Nonnull String name, @Nullable V value) {
    return switch (name) {
      case DB -> new Config((Database) value, cache);
      case CACHE -> new Config(db, (Cache) value);
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    };
  }

  @Override
  public Set<String> propertyNames() {
    return Set.of(DB, CACHE);
  }

}
```

Then, from the `Config` object, we can access `db.url` or `cache.maxSize`.

Implementing this is not difficult, but tedious, see [model](../model) to see how generated model objects can implement `PropertyBasedObject`.

`MapPropertyResolver` also provides helpers to flatten or un-flatten a hash map:

Given the following yaml data

```yaml
db:
  url: jdbc://localhost:1234
  username: admin
  password: secret
cache:
  url: redis://localhost:2345
  maxSize: 10000
```

It can be flattened to:

```yaml
db.url: jdbc://localhost:1234
db.username: admin
db.password: secret
cache.url: redis://localhost:2345
cache.maxSize: 10000
```

Lists are flattened by adding a nested key with the position of the element in the list:

```yaml
rest:
  cors:
    headers:
      - authorization
      - content-type
      - accept
```

Would be flattened to:

```yaml
reast.cors.headers.0: authorization
reast.cors.headers.1: content-type
reast.cors.headers.2: accept
```

## Merge

The [`MergeStrategy`](src/main/java/dev.apres.scaffolding/merge/MergeStrategy.java) interface provides a way to merge 2 objects together: a base object
and an override value.

The [`OverrideMergeStrategy`](src/main/java/dev.apres.scaffolding/merge/OverrideMergeStrategy.java), available through `MergeStrategy.override()`
provides a simple implementation that simply returns the override value, unless the 2 objects to merge are maps, in which case, the 2 maps are merged,
where for any key present in both maps, the 2 values are merged, following the same logic. Values present only in 1 of the maps are preserved as-is.

If the override value is `null`, then the returned merge value is `null`.

Assuming the following base structures:

```yaml
db:
  url: jdbc://localhost:1234
  username: read_only
cache:
  url: redis://localhost:2345
  maxSize: 10000
```

and override value:

```yaml
db:
  username: adming
  password: secret
```

merging them using the `OverrideMergeStrategy` would result in:

```yaml
db:
  url: jdbc://localhost:1234
  username: adming
  password: secret
cache:
  url: redis://localhost:2345
  maxSize: 10000
```

The [`AppendMergeStrategy`](src/main/java/dev.apres.scaffolding/merge/AppendMergeStrategy.java), available through `MergeStrategy.append()` provides a
more complex implementation where the user can control the behaviour by adding control flags in the override value:

* the default behaviour is similar to the `OverrideMergeStrategy`, except that for values that are iterables, the 2 iterables are combined rather than
  one overriding the other
* if both values are maps:
  * if the override value contains the `__merge` key, and the value is `override`, then the base value is ignored, and the override value is used
  * if the override value contains the `__remove` key, then the keys listed as the value are removed from the base map before proceeding to merging
    the 2 maps. The list of keys to remove can be provided as a list, or a comma-separated list
* if both values are iterable and one of the element in the override value is a map:
  * if it contains the `__merge` key with the `override` value, then the base value is ignored, and the override value is used
  * if it contains the `__remove` key, then the elements listed as the value are removed from the base list. If the value is a comma-separated string,
    then it is split to a list, assuming the elements of the base list are strings
  * if it contains the `__id` key, then each element is expected to be a map, with a non-null identifier under the key provided by the value of the
    `__id` entry. The elements in both lists are then merged based on their identifier
    * if the map also contains the `__remove` key, then the identifiers listed by the `__remove` value are removed from the base list
* if the override value is `null`, then the base value is returned

Examples:
<table>
<tr>
<th>description</th>
<th>base</th>
<th>override</th>
<th>merged<br/><pre>MergeStrategy.append().merge(base, override)</pre></th>
</tr>
<tr>
<td>Use the override map value</td>
<td>

```yaml
map:
  k1: v1
  k2: v2
```

</td>
<td>

```yaml
map:
  __merge: override
  k3: v3
```

</td>
<td>

```yaml
map:
  k3: v3
```

</td>
</tr>
<tr>
<td>Merge 2 maps, but remove keys from the base map</td>
<td>

```yaml
map:
  k1: v1
  k2: v2
  k3: v3
```

</td>
<td>

```yaml
map:
  __remove: k1,k2
  k4: v4
```

</td>
<td>

```yaml
map:
  k3: v3
  k4: v4
```

</td>
</tr>
<tr>
<td>Use the override list value</td>
<td>

```yaml
list:
  - v1
  - v2
```

</td>
<td>

```yaml
list:
  - __merge: override
  - v3
```

</td>
<td>

```yaml
list:
  - v3
```

</td>
</tr>
<tr>
<td>Remove elements from the base list</td>
<td>

```yaml
list:
  - v1
  - v2
  - v3
```

</td>
<td>

```yaml
list:
  - __remove: v1, v2
  - v4
```

</td>
<td>

```yaml
list:
  - v3
  - v4
```

</td>
</tr>
<tr>
<td>Merge elements in the lists with the same identifier</td>
<td>

```yaml
list:
  - id: e1
    key: v1
  - id: e2
    key: v2
```

</td>
<td>

```yaml
list:
  - __id: id
  - id: e1
    key: override
  - id: e3
    key: v3
```

</td>
<td>

```yaml
list:
  - id: e1
    key: override
  - id: e2
    key: v2
  - id: e3
    key: v3
```

</td>
</tr>
<tr>
<td>Merge elements in the lists with the same identifier, and remove elements from the base list by their identifier</td>
<td>

```yaml
list:
  - id: e1
    key: v1
  - id: e2
    key: v2
  - id: e3
    key: v3
```

</td>
<td>

```yaml
list:
  - __id: id
    __remove: e1
  - id: e2
    key: override
  - id: e4
    key: v4
```

</td>
<td>

```yaml
list:
  - id: e2
    key: override
  - id: e3
    key: v3
  - id: e4
    key: v4
```

</td>
</tr>
</table>

## Version

The [`Version`](src/main/java/dev.apres.scaffolding/version/Version.java) record is a wrapper around the attributes of a JAR file's manifest.

When the JAR is built by a Maven build using the parent POM of this project, or a similar configuration adding: `X-Build-Number`, `X-Build-Time` and
`X-Build-Revision` to the Manifest. See [build](../../build), then one can simply use `Version.loadFor(MyClass.class)` to get the version information.
The actual version number is read from the `Implementation-Version` attribute, which should be available for most JARs.

For classes without those attributes, the attribute names can be provided to the `loadFor` method if available, other default values will be used.

## Resolvers

The [`Resolver`](src/main/java/dev.apres.scaffolding/resolver/Resolver.java) interface provides a simple API to resolve a string with references in it.

The [`PatternReplacementResolver`](src/main/java/dev.apres.scaffolding/resolver/PatternReplacementResolver.java) implementation based on pattern matching
looking for the name of the reference to look up in a map providing the values to replace with.

The pattern must have at least one capture group providing the name of the reference to look up, and an optional group for a default value is the
reference can't be found in the replacements.

For instance, to replace references expressed as `${property:default}` in a text:

```java
Resolver resolver = new PatternReplacementResolver('$', '{', '}', ':', Map.of(
    "property1", "v1",
    "property2", "v2"
));

String resolved = resolver.resolve("text with ${property1:d1}, ${property2} and ${property3:d3}");
// will resolve to "text with v1, v2, d3
```

By default, if a reference can't be found, an exception is thrown. There are 2 other behaviours provided:

* `Resolver.PRESERVE`, which will preserve the original value in the text
* `Resolver.EMPTY`, which will replace with an empty string

Additional behaviours can be implemented and provided as a parameter to the `resolve` method.

The resolution is recursive and stops when the value is no longer modified, meaning that resolved values can themselves point to other references to
resolve. There is a safeguard to prevent infinite loops (if `ref1` resolves to `${ref1}`), and there is also a safeguard to prevent too deeply nested
resolutions: if a value can't be resolved after 10 iterations of resolution, it will stop.

## Terminator

The [`Terminator`](src/main/java/dev.apres.scaffolding/lifecycle/Terminator.java) interface defines an API to register a
[`Terminable`](src/main/java/dev.apres.scaffolding/lifecycle/Terminable.java), which is simply a service that can gracefully be terminated.

The `Terminable` can specify a `Priority` with which it should be shut down, where a high priority means that it should be shut down first, and low
priority last. It can also specify constraints to be shut down before or after other services by providing their types as a `Class<?>`.

The `Terminator` implementation will then order the services according to the priority and constraints provided. The exact ordering will be
implementation-specific. The [`ToppologicalSortTerminator`](src/main/java/dev.apres.scaffolding/lifecycle/ToppologicalSortTerminator.java) provides an
implementation that will:

* first order the services in the reverse order they were registered within each priority:
  * the last `Terminable` registered with the `HIGH` priority will be terminated first
  * the first `Terminable` registered with the `LOW` priority will be terminated last
* then it will **try** to respect the constraints between services using a [topological sort](https://en.wikipedia.org/wiki/Topological_sorting)
  ignoring cycles:
  * if there are no cycles or conflicting constraints, then they will al be respected and the services will be re-ordered
  * if there are cycles or conflicting constraints, then the constraints on the `Terminable` running first will be applied, the conflicting
    constraints on lower priority `Terminable` will be ignored. If `A` is first registered as running before `B` and then is registered `B` as running
    after `A`. From the original sorting based on insertion order, `B` will be first, and the topological sort will apply `B`'s constraint to run
    after `A`, so `A` will run first, then `B` and we will ignore the constraint that `A` should run after `B` since it conflicts with
    `B`'s constraint.

The `Terminator` needs to be registered as a shutdown hook in the JVM so that it runs when the JVM is shutting down with
`Runtime.getRuntime()#addShutdownHook`. See [app](../app).

## Sortable

The [`Sortable`](src/main/java/dev.apres.scaffolding/sort/Sortable.java) provides a simple interface to implement when there is a need to sort things
based on a simple integer order.

It also provides convenient methods to get the `first` and `last` order, without having to worry about what the actual value is, as well as methods to
get an order that is before or after another.

## Value Type

When dealing with values of unknown types at compile time, while still requiring to execute type-specific operations, the
[`ValueType`](src/main/java/dev.apres.scaffolding/type/ValueType.java) abstraction may help. It is simply a wrapper around a Java type with methods to
cast a value to that type, including parsing a string into the desired type.

Users are free to implement their own types, but some common types are provided:

* [`SimpleType`](src/main/java/dev.apres.scaffolding/type/SimpleType.java) to represent simple types: `boolean`, `number`, `date time`, `string` and
  `array of bytes`
* [`NumberType`](src/main/java/dev.apres.scaffolding/type/NumberType.java) when specific number types are required, this provides access to all types of
  numbers defined in the JDK: `short`, `int`, `long`, `BigInteger`, `float`, `double`, and `BigDecimal`. The `SimpleType#NUMBER` simply delegates all
  logic to `NumberType#BIG_DECIMAL`
* [`DateType`](src/main/java/dev.apres.scaffolding/type/DateType.java) when only a date or a time is required, this provides logic to deal with
  `LocalDate`   and `LocalTime`. The `SimpleType#DATE_TIME` simply delegates all logic to `DateType#ZONED_DATE_TIME`
* [`EnumType`](src/main/java/dev.apres.scaffolding/type/EnumType.java) to represent Java enums
* [`NullType`](src/main/java/dev.apres.scaffolding/type/NullType.java) to represent a null value. See [Null](#null)
* [`ArrayType`](src/main/java/dev.apres.scaffolding/type/ArrayType.java) to represent an array (either an actual array, or any `Iterable`, it is simply a
  wrapper around another `ValueType` to represent the elements of the array. When discovering the type of the elements in an array, only the first
  non-null element is evaluated. If the array has elements of different types, a custom type may be required.
* [`DictType`](src/main/java/dev.apres.scaffolding/type/StructType.java) to represent dictionaries (`Map`), simply wrapping the type of the keys and
  values. Similar to the array type, when discovering the type of the entries in the map, only the first entry with a non-null key and value is
  evaluated. If the array has elements of different types, a custom type may be required.
* [`ObjectType`](src/main/java/dev.apres.scaffolding/type/ObjectType.java) to represent any value
* [`StructType`](src/main/java/dev.apres.scaffolding/type/StructType.java) to represent a dictionary with named keys

To help discover the type of a value, the static `inferType` methods in [`ValueAndType`](src/main/java/dev.apres.scaffolding/type/ValueAndType.java)
provide logic to loop through a list of candidate `ValueType`, which will check, in the order they are provided, if the value matches the expected
type, or can be parsed into the type if the value is a string. If no candidates are provided, it will resolve into one of the types defined
in `SimpleType`, an `EnumType`, an `ObjectType`, or an array or dictionary of those types.

The `ValueAndType` object returned is simply a wrapper around the value, its inferred type, and the string is was parsed from, if the origin value was
a string.

The order in which the candidates are provided matters. If `SimpleType#STRING` is first in the list and the value is a string, then it will match and
no parsing will occur for the other candidate types.

## Range

The ['Range`](src/main/java/dev.apres.scaffolding/range/Range.java) interface provides a simple API to represent a range of values with a lower bound,
inclusive or exclusive, and an upper bound, inclusive or exclusive.

The [`ComparableRange`](src/main/java/dev.apres.scaffolding/range/ComparableRange.java),
[`NumberRange`](src/main/java/dev.apres.scaffolding/range/NumberRange.java), and [`DateRange`](src/main/java/dev.apres.scaffolding/range/DateRange.java)
provide an implementation for any `Comparable`, `Number` or `TemporalAccessor` respectively.

## Utilities

### Check

There are a lot of libraries offering ways to check an assertion and throw an exception if it is not met, the JDK for instance has
`Objects#requireNonNull`. This [`Check`](src/main/java/dev.apres.scaffolding/util/Check.java) is similar, but simply provides a way to check that a
condition (`boolean`) is true, if not throw an exception using a `Message`.

```java
Check.that(collection.isEmpty(), () -> SimpleMessage.of("collection expected to be empty, but has {} elements", collection.size()));
```

### Loop

Since Java8, the Stream API provides a convenient way to process a list of elements, without needing for or while loops. Although convenient, the
performance of the Stream API is far below a simple for loop. In time-sensitive applications, it can have a significant impact.

The [`Loop`](src/main/java/dev.apres.scaffolding/util/Loop.java) utility provides utility methods to do the most common processing tasks on iterables or
maps using a regular for loop, but resulting in a concise code for the user like the Stream API would.

By default, it collects elements into Guava's `ImmutableList` or `ImmutableMap`, which don't allow null values. The behaviour can be modified by
passing an option to collect into a mutable list/map, which will result in using the JDK's `ArrayList` or `HashMap`. The options also allow to collect
into a `Set` rather than list, a sorted map, or a map preserving the order of the keys.

### Dates

The [`Dates`](src/main/java/dev.apres.scaffolding/date/Dates.java) utility provides helper methods to work with the `java.time` package, especially
the `ZonedDateTime` objects and timestamps. There is nothing interesting about this utility, it simply provides shortcuts for common date and time
operations.

It primarily works with `ZonedDateTime` to avoid any confusion about the time zone used and it can be used in place of `LocalDate`, `LocalTime` or
`LocalDateTime` even when the time zone doesn't matter.

This is a utility that doesn't expose static methods, rather the helper methods can be accessed through `Dates.INSTANCE`. This allows to more easily
mock time in unit tests where needed by injecting an instance of `Dates` with a mocked clock, rather than having to modify the clock in the
`Dates` utility itself.

### Maths

Exact math in Java isn't a given! `0.2 + 0.1` is not equal to `0.3`! The way to get the right value is by using `BigDecimal`. To make it a little
easier to do exact math without having to always think of using big decimals, the [`Maths`](src/main/java/dev.apres.scaffolding/util/Maths.java)
utility exposes methods to add, subtract, multiply and divide 2 numbers (of nay type) and will properly convert them to a `BigDecimal` before applying
the operation. And `Maths.add(0.2, 0.1)` does return `0.3`.

Java has exact math utilities in `Math`, however they all expect specific types of numbers, and still require to be careful about overflow. This is
more flexible.

### One of and first

> **TODO**

### Null

[`Null`](src/main/java/dev.apres.scaffolding/Null.java) is a simple placeholder for a `null` value when `null` values are not allowed. It can be used for
different use cases:

* as an element in a list that doesn't allow `null` values
* as a more explicit type than `Void` or `Object` for generics. `Void` means that only `null` can be passed as an argument or returned, which may not
  be an option if there are checks for `null` values. And `Object` is too broad and means that any value could be used, which may not be desired.

This might seem like a hack, but as a general rule `null` values should be avoided, and APIs should use the `@Nonnull` and `@Nullable` annotations to
identify what can or cannot be `null`. It is better to annotate something with `@Nonnull` for the 99% of cases where it will indeed be non-null and
use a placeholder for the rare cases where it might be, rather than accept `null` values and require additional `null` checks in the code.

## Test

Testing code is hard, or harder than it should be!
There are a lot of things we can do to make it easier to test the code, mostly by following good practices and proper design where classes are
responsible for a single thing, or few things. Writing unit tests should then be relatively straightforward, however it can still sometimes feel
repetitive. Test can also sometime randomly failed when run in a suite, while they work when running on their own. This is especially true when there
is static initialization code. If a test expects the initialization to not have already occurred when it runs, any test that ran before, that used the
class would have initialized the code, making the next test fail.

A good practice would be to avoid static code, but that's always possible or practical. Or one could run each test in a separate JVM, but that is
prohibitively expensive and slow.

We're not addressing all those concerns here, there may not even be a way to address them, however we can try to make it easier for the most common
cases we encounter. One common one are loggers, which should be static. If a test wants to mock a logger to make sure the proper logs are emitted for
a given input, this can only happen if the test is the first one using the class. Otherwise, the logger would already be initialized, and being
private and static, there are no good ways to update it even through reflection.

[`BaseTest`](src/test/java/dev.apres.scaffolding/test/BaseTest.java) is meant to be a base test class that all unit tests should extend that makes sure
that all loggers looked up through the [`Logs`](src/main/java/dev.apres.scaffolding/log/Logs.java) utility are mocked, so that any class can then verify
invocations if needed. This does mean that no logs will be output to the console or a file during unit tests, but that shouldn't be a concern, as unit
tests shouldn't need logs and use a no-op logger anyway.

`BaseTest` also extends the `Mockito` class for convenience.

Another way we can help simplify writing some unit tests is by having common test cases easily available to test classes. One way to do that is y
creating an abstract class that can be extended, where common test cases are implemented. This works, however Java doesn't allow polymorphism, and so
a test class can only extend one other class. If a class has multiple behaviours that are commonly testable by different test cases, only one can be
re-used. Instead of defining the common test cases in abstract classes, we can define them in interfaces, where `default` methods can be declared,
allowing test classes to implement as many as needed.

Being interfaces does come with restrictions, namely the test cases cannot share variables, but that shouldn't be an issue given that tests should be
independent of each other. We generally would define shared variables in a `@BeforeEach` method, something similar can be done simply by exposing the
common variables through methods.

We provide the following common testing behaviours:

- [`TestHelper`](src/test/java/dev.apres.scaffolding/test/TestHelper.java), which doesn't actually define any test case, but provides access to the class
  under test, based on the name of the test class, assuming that `MyClassTest` is a test class for `MyClass`
- [`TestUtilities`](src/test/java/dev.apres.scaffolding/test/TestUtilities.java), providing test cases to make sure that utility classes are `final`, and
  have a `private` constructor that throws an exception. This doesn't provide much value, but might sometime be required to make sure code coverage
  thresholds are met.
- [`TestModelObject`](src/test/java/dev.apres.scaffolding/test/TestModelObject.java), providing test cases to make sure that a model object (a data
  class) properly implements the `equals`, `hashCode` and `toString` contract using both custom logic
  and [EqualsVerifier](https://jqno.nl/equalsverifier/).
- [`TestImmutable`](src/test/java/dev.apres.scaffolding/immutable/TestImmutable.java), which extends `TestModelObject`, providing additional test cases
  for immutable objects making sure that they can be duplicated, and that provided test instances cover non-null, non-empty values for all model
  properties

By convention, `*Test` is a concrete test class, while `Test*` is an interface providing re-usable testing behaviour.

There are also helper methods exposed through test interfaces for convenience:

- [`TestReflection`](src/test/java/dev.apres.scaffolding/test/TestReflection.java) to help with reflective operations in unit tests. It simply delegates
  to the [`Reflections`](src/test/java/dev.apres.scaffolding/test/Reflections.java) test utility, which can be used when static access is needed
