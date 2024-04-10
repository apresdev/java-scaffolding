# Model Objects

This module provides a [`Model`](api/src/main/java/dev.apres.scaffolding/model/annotation/Model.java) annotation, along with an annotation processor to
generate model objects from simple interfaces.

It is an abstraction on top of the [Immutables](https://immutables.github.io/) library to simplify the integration with other modules in this project.
It doesn't support all the bells and whistles that Immutables has, it only uses a subset of features that we found most commonly used in our projects.
For use cases not supported, it is always possible to use Immutables directly, without using the abstraction layer provided here.

The `Model` annotation can be configured with the following, although default values should be good enough most of the time:

* `visibility` controls the visibility of the generated class (and the Immutables implementation). By default, it is the same as the model interface,
  but can be changed to `PACKAGE` to restrict the visibility of the generated classes to be package-protected. This means that the creation of new
  instances needs to be exposed by the user.
* `secretMask` controls the mask used in place of the actual property value in the `toString` implementation for properties annotated with
  `Secret` (`***` by default).
* `lazyHash` controls if the hash is computed each time it is accessed or if it is cached and lazily computed the first time it is accessed. Given
  that objects are immutable, it makes sense to cache the hash, and this is enabled by default.
* `ignore` to define the list of properties that should not take part in serialization (or ignored when deserializing)
* `ignoreUnknown` to define whether unknown properties should be ignored when deserialization
* `jacksonIntegration` controls if [`Jackson`](https://github.com/FasterXML/jackson) annotations are added to the generated classes to make the model
  objects serializable. This is enabled by default, which requires Jackson to be available in the classpath, specifically the
  `jackson-annotation` and `jackson-databind` modules. If the model objects don't need to be serializable and Jackson is not available in the
  classpath, disable this. A warning will be shown if this is enabled, but Jackson is not in the classpath.

All public, no-argument with a return value methods defined in the model interface will be considered to be a model property. The `Ignore`
annotation can be used to ignore such method if it isn't a model property. To further control the behaviour of the property, the following annotations
can be used:

* `@Property` allows to provide additional information about the property:
  * `name` its name, if different from the name of the Java method
  * `alias` if the property has aliases (from deserialization maybe)
  * `singular` to identify the singular form of a plural property. This is used to generate the `add*` or `put*` method in the implementing class to
    add to a list, or put in a map. The singular form is also automatically added as an alias to the property.
  * `singletonBehaviour` to generate a deserializer for the property that will allow a single value rather than a list in the serialized content,
    if `jacksonIntegration` is enabled on the model. The value can be:
    * `ALLOW` to allow deserialization of singleton values
    * `COMMA_SEPARATED` to allow deserialization of singleton values, and if the value is a string, read it as a comma-separated list
    * `DENY` to not allow singleton values
  * `type` to specify the type of the property, which is `STANDARD` by default, but can be changed to `COMPUTED` for a value computed from other
    properties in the object, or `LAZY` for a lazily computed value.
  * `any` applies only to hash maps with string keys to indicates that any property other than the ones declared in the model should be put in the
    hash map
  * `allowAccessByName` indicates if the property can be accessed by its name when the model implements `PropertyBasedObject`
  * `description` to provide a description of the property for documentation purposes. TODO not used for now, but could be for the generation of a
    JSON schema or similar
* `@Secret` marks a property that should be redacted in the `toString` implementation to avoid exposing secret values like passwords
* `@Transient` marks a property that shouldn't take part in the `equal` and `hashCode` contract, it is also excluded from the `toString`
  implementation. Properties defined as `LAZY` are always transient, even if the annotation is not present
* `@ToString`, `@Equals` and `@HashCode` identify the methods that should be used as the `toString`, `equals` and `hashCode` implementations. The
  methods must respect the contract: `String myToString()`, `boolean myEquals(Object other)` and `int myHashCode()` respectively. It is not
  recommended to provide those methods, the Immutables implementation will take care of it, but in exceptional cases one might need custom logic.
* `@PluralDictionary` is an annotation that can be provided on a type or a package that provides a singular to plural form mapping to use for
  properties declared within the scope of the element where the annotation is placed. If placed on a package, it is used for all model objects within
  the package. If it is placed on a class, it is used for all model properties in the class, as well as model properties of inner classes, if any.

It is recommended to always annotate model properties (except primitives) with `@Nonnull` or `@Nullable` to make things explicit. The annotation
processor will produce a warning if that's not the case.

A simple model object looks like:

```java
@Model
interface MyModel {

  @Nonnull
  String myStringProperty();

  int myInt();

}
```

## Access to properties by their name

If the model interface also implements [`PropertyBasedObject`](../core/src/main/java/dev.apres.scaffolding/property/PropertyBasedObject.java), then the
generated model object will implement the interface to provide access to the properties by their name:

```java
@Model
interface MyModel extends PropertyBasedObject {

  @Nonnull
  String myStr();

  int myInt();

}
```

Would generate an implementation that can be used to do:

```java

MyModel obj = _MyModel.builder().myStr("str").myInt(2).build();
// access the str or int properties by their name
obj.get("str");
obj.get("int");
// or update their value
MyModel newObj1 = obj.with("str", "newValue");
MyModel newObj2 = obj.with("int", 3);
```

## Serialization

When Jackson is in the classpath and `jacksonIntegration` is enabled, serialization of model objects with a
[`Serializer`](../serde/api/src/main/java/dev.apres.scaffolding/serde/Serializer.java) will be transparent. Deserialization will also be provided that
the [`ImmutableModelModule`](api/src/main/java/dev.apres.scaffolding/model/ImmutableModelModule.java) is in the dagger graph, which is the case by
default when using `DefaultJacksonModule`.

To deal with polymorphic type, the
[`JacksonTypeInfo`](../serde/jackson/common/src/main/java/dev.apres.scaffolding/serde/jackson/polymorphism/JacksonTypeInfo.java) annotation needs to be
set on the parent type. Sub models can then specify the `typeIdentifier` property of the `@Model` annotation to provide the type identifier to use for
serialization.

This will generate the Dagger module defining the polymorphic type binding needed for seamless deserialization. The Dagger module then simply needs to
be added to the Dagger graph.

> Note that if dagger, or the `serde-api` module is not in the Classpath, the generated code will not compile.

## Test

The [`TestGeneratedModelObject`](api/src/test/java/dev.apres.scaffolding/model/annotation/TestGeneratedModelObject.java) interface provides a testing
behaviour on top of [`TestImmutable`](../core/src/test/java/dev.apres.scaffolding/immutable/TestImmutable.java):

```java
class MyModelTest extends BaseTest implements TestGeneratedModelObject<MyModel> {

  @Override
  public InstanceWrapper<MyModel> instances() {
    return new InstanceWrapper<>(
        () -> _MyModel.builder().myStr("str1").myInt(2).build(),
        _MyModel.builder().myStr("str2").myInt(-1).build();
    );
}
```
