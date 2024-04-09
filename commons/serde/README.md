# Serde

There are lots of serialization libraries available in Java, [Jackson](https://github.com/FasterXML/jackson) being probably the most widely used.
Jackson is great, performant, very flexible, supports many formats and advanced features like polymorphism. However, it does require some logic to
wrap the common configuration to use and provide access to a single `ObjectMapper` instance. This module provides abstractions around (de)
serialization and an implementation with Jackson, that can easily be configured.

## API

The [`api`](api) module defines a [`Serializer`](api/src/main/java/dev.apres.scaffolding/serde/Serializer.java) and
[`Deserializer`](api/src/main/java/dev.apres.scaffolding/serde/Deserializer.java) interfaces, that are implementation-agnostic. They provide abstractions
to (de)serialize to/from a string, array of bytes or a stream, with behaviour that can be controlled through the
[`SerializationContext`](api/src/main/java/dev.apres.scaffolding/serde/SerializationContext.java) and
[`DeserializationContext`](api/src/main/java/dev.apres.scaffolding/serde/DeserializationContext.java) respectively.

Both interfaces inherit [`ContentHandler`](api/src/main/java/dev.apres.scaffolding/serde/ContentHandler.java) exposing the media type and file extensions
supported by the (de)serializer, which can be used to lookup the right (de)serializer given a file or payload with a content-type.

The [`Serde`](api/src/main/java/dev.apres.scaffolding/serde/Serde.java) interface simply combined the 2 to expose for serialization and deserialization
features.

Deserialization requires to know the type of object to deserialize to. The `Deserializer` interface relies on the `TypeWrapper` utility to express
generic types.

### Context

For both serialization and deserialization, the context can be configured to:

* modify the date and time formatter to use to (de)serialize dates
* modify the time zone to use for dates

Serialization can further be configured to:

* Include null end empty values, excluded by default
* Prettify the output
* When writing to a stream, eave the stream open

### Polymorphism

When deserializing, one doesn't always know the exact type of objects to deserialize into, there could be different types of objects, all implementing
a common interface. In those cases, we need to provide additional information so that deserialization can pick the right type of object.

To do this, we need to add a property when serializing, so that we can discriminate when deserializing. Then the deserialization logic need to use
this extra property to find the actual implementation to instantiate.

To help with this, in a library-agnostic way, we define
a [`PolymorphicBinding`](api/src/main/java/dev.apres.scaffolding/serde/polymorphism/PolymorphicBinding.java) binding a type identifier (the value of the
extra property to include when serializing), the common contract (interface) shared by implementations, and the actual implementation type. Then
a [`PolymorphicResolver`](api/src/main/java/dev.apres.scaffolding/serde/polymorphism/PolymorphicResolver.java) can provide the type identifier for a
given implementation, or the implementation to use for a given type identifier and contract.

Even though we only provide an implementation of the serialization abstraction with Jackson, there is still value in having this abstraction as
Jackson only supports polymorphism through annotations by explicitly listing all known implementations on the contract interface. This means that all
implementations need to be known at compile-time, and need to be available in the classpath. There are cases where one might need to dynamically
register implementations at runtime. Wiring a `PolymorphicBinding` through dependency injection allows for runtime resolution.

**Jackson native polymorphic example**

```java

@JsonTypeInfo(use = Id.NAME, property = "type")
@JsonSubTypes({
    @Type(Dog.class),
    @Type(Cat.class)
})
interface Pet {
  ...
}

@JsonTypeName("dog")
class Dog implements Pet {
  ...
}

@JsonTypeName("cat")
class Cat implements Pet {
  ...
}
```

**Example with polymorphic binding**

```java
// the JacksonTypeInfo annotation is a custom annotation from the Jackson implementation
// it is unfortunately required as Jackson requires to provide the TypeIdResolver (what maps a type identifier to an implementation) through an
// annotation, rather than resolving it dynamically at runtime
// so this is not fully implementation-agnostic, but it requires a lot less Jackson-specific logic than the native solution
@JacksonTypeInfo
interface Pet {
  ...
}

class Dog implements Pet {
  ...
}

class Cat implements Pet {
  ...
}

// dagger module where the bindings are provided
@Module
interface PolymorphicBindingModule {

  @Provides
  @IntoSet
  @Singleton
  static PolymorphicBinding provideTableBinding() {
    return PolymorphicBinding.of("dog", Pet.class, Dog.class);
  }

  @Provides
  @IntoSet
  @Singleton
  static PolymorphicBinding provideChairBinding() {
    return PolymorphicBinding.of("cat", Pet.class, Cat.class);
  }

}
```

See [model](../model) for the declaration of serializable model objects, including polymorphism, that doesn't require Jackson-specific annotations.

### Converters

A [`Converter`](api/src/main/java/dev.apres.scaffolding/serde/Converter.java) can convert one type of Java object into another type. For instance, a
generic data structure like a hash map, can be converted into a more specific POJO by mapping the keys of the map to the fields of the POJO. Or
vice-versa, to convert a POJO into a map. Or from one POJO to another with possibly fewer fields.

## Jackson

The [`jackson`](jackson) module provides an implementation of the (de)serialization abstraction using Jackson in 3 different formats:

* JSON with [`JsonModule`](jackson/json/src/main/java/dev.apres.scaffolding/serde/jackson/json/JsonModule.java)
* YAML with [`YamlModule`](jackson/yaml/src/main/java/dev.apres.scaffolding/serde/jackson/yaml/YamlModule.java)
* [Smile](https://github.com/FasterXML/smile-format-specification), which is a binary JSON with
  [`SmileModule`](jackson/smile/src/main/java/dev.apres.scaffolding/serde/jackson/smile/SmileModule.java)

> Note that for the Jackson implementation, the configuration to control date (de)serialization only applies to `ZonedDateTime` objects.

The [`DefaultJacksonModule`](jackson/common/src/main/java/dev.apres.scaffolding/serde/jackson/DefaultJacksonModule.java) provides all the Dagger module
to use the default Jackson configuration suggested, which includes:

* registration of the [Blackbird](https://github.com/FasterXML/jackson-modules-base/tree/2.17/blackbird) Jackson module for better performance
* registration of the [Jdk8](https://github.com/FasterXML/jackson-modules-java8) Jackson module to support new data types introduced in Java 8
* registration of the [Guava](https://github.com/FasterXML/jackson-datatypes-collections/tree/2.17/guava) Jackson module to support Guava collection
  types
* registration of the string, array of bytes and stream deserializers with
  [`JacksonDeserializerModule`](jackson/common/src/main/java/dev.apres.scaffolding/serde/jackson/deserializer/JacksonDeserializerModule.java)
* custom configuration with the modules defined
  in [`ConfiguratorModule`](jackson/common/src/main/java/dev.apres.scaffolding/serde/jackson/config/ConfiguratorModule.java)
  * support per-request date formatter and time zone
  * support case-insensitive enums
  * ignore null and empty values by default
  * support for deserializing into generated model objects with the Immutable library
* registration of the module to handle
  polymorphism: [`JacksonPolymorphicModule`](jackson/common/src/main/java/dev.apres.scaffolding/serde/jackson/polymorphism/JacksonPolymorphicModule.java)

At a minimum one needs the [`JacksonModule`](jackson/common/src/main/java/dev.apres.scaffolding/serde/jackson/JacksonModule.java) and one to the JSON,
YAML or Smile module. All the other modules are optional.

To further modify the configuration, one can provide custom
[`JacksonConfigurator`](jackson/common/src/main/java/dev.apres.scaffolding/serde/jackson/config/JacksonConfigurator.java) or additional Jackson module in
the dagger graph.
