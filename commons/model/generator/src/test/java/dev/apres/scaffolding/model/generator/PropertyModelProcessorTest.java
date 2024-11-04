package dev.apres.scaffolding.model.generator;

import java.util.List;
import java.util.stream.Stream;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.truth.Truth;
import com.google.testing.compile.JavaSourcesSubjectFactory;
import org.apache.commons.lang3.StringUtils;
import org.immutables.processor.ProxyProcessor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.util.Loop;

class PropertyModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testWithAllowPropertyAccessByName() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          {}

          {}
        }
        """, packageAndImports(), defaultGeneratedModelAnnotations(), constantsAndStr(), methodImpl());
    compile(source("""
                   package dev.apres.scaffolding.model.generator.test;

                   import dev.apres.scaffolding.model.annotation.Model;
                   import dev.apres.scaffolding.property.PropertyBasedObject;
                   import javax.annotation.Nonnull;

                   @Model
                   public interface MyModel extends PropertyBasedObject<MyModel> {
                     @Nonnull
                     String str();
                   }
                   """))
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testWithAllowPropertyAccessByNameWithSingularForm() throws Exception {
    String expected = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.annotation.JsonAlias;
        import com.fasterxml.jackson.annotation.JsonProperty;
        import com.fasterxml.jackson.databind.annotation.JsonSerialize;
        import com.google.common.collect.ImmutableList;
        import com.google.common.collect.ImmutableMap;
        import com.google.common.collect.ImmutableSet;
        import dev.apres.scaffolding.property.PropertyResolver;
        import dev.apres.scaffolding.type.ValueAndType;
        import dev.apres.scaffolding.type.ValueType;
        import java.lang.Iterable;
        import java.lang.Object;
        import java.lang.Override;
        import java.lang.String;
        import java.lang.SuppressWarnings;
        import java.util.AbstractMap;
        import java.util.List;
        import java.util.Map;
        import java.util.Set;
        import javax.annotation.Nonnull;
        import javax.annotation.Nullable;
        import javax.annotation.processing.Generated;
        import org.immutables.value.Value;

        @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel", "dev.apres.scaffolding.model.generator.ModelProcessor" })
        {}
        {}
        @JsonSerialize
        public abstract class _MyModel_Model implements MyModel {
          private static final Set<String> WRITABLE_PROPERTIES = ImmutableSet.<String>builder()
            .add("children")
            .build();

          private static final Set<String> PROPERTIES = ImmutableSet.<String>builder()
            .addAll(WRITABLE_PROPERTIES)
            .build();

          private static final Set<String> ALL_PROPERTIES = ImmutableSet.<String>builder()
            .addAll(PROPERTIES)
            .add("child")
            .build();

          private static final Map<String, ValueType> PROPERTY_TYPES = ImmutableMap.<String, ValueType>builder()
            .put("children", ValueAndType.parameterizedTypeFor(Iterable.class, ImmutableList.<ValueType>builder()
              .add(ValueAndType.typeFor(String.class))
              .build()))
            .build();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#children", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("children")
          @JsonAlias({ "child" })
          public abstract List<String> children();

          public abstract MyModel withChildren(Iterable<String> children);

          @Override
          @Nullable
          @SuppressWarnings({ "unchecked" })
          public <V> V getTopLevel(String name) {
            return (V) switch(name) {
              case "children", "child" -> children();
              default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
            }
            ;
          }

          @Override
          @Nonnull
          @SuppressWarnings({ "unchecked", "cast" })
          public <V> MyModel withTopLevel(String name, V value) {
            return switch(name) {
              case "children", "child" -> withChildren(PROPERTY_TYPES.get("children").cast(value));
              default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
            }
            ;
          }

          @Override
          @Nonnull
          public Set<String> propertyNames() {
            return PROPERTIES;
          }

          @Override
          @Nonnull
          public Set<String> propertyNamesAndAliases() {
            return ALL_PROPERTIES;
          }

          @Override
          @Nonnull
          public Set<String> writablePropertyNames() {
            return WRITABLE_PROPERTIES;
          }

          @Override
          @Nonnull
          public Iterable<Map.Entry<String, Object>> entries() {
            var entries = ImmutableList.<Map.Entry<String, Object>>builder();
            entries.add(new AbstractMap.SimpleImmutableEntry<>("children", children()));
            return entries.build();
          }
        }
        """, immutableAnnotation(true), styleAnnotation(SAME, "\"child:children\"", SECRET));
    compile(source("""
                   package dev.apres.scaffolding.model.generator.test;

                   import dev.apres.scaffolding.model.annotation.Model;
                   import dev.apres.scaffolding.property.PropertyBasedObject;
                   import java.util.List;
                   import javax.annotation.Nonnull;

                   @Model
                   public interface MyModel extends PropertyBasedObject<MyModel> {
                     @Nonnull
                     @Model.Property(singular = "child", singletonBehaviour = Model.SingletonBehaviour.DENY)
                     List<String> children();
                   }
                   """))
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @ParameterizedTest
  @MethodSource("parameterizedProperties")
  void testWithAllowPropertyAccessByNameParameterizedProperty(
      List<String> imports,
      String type,
      String withType,
      String rawType,
      List<String> argumentTypes
  ) throws Exception {
    var argEntries = Loop.map(argumentTypes, arg -> Messages.format(".add(ValueAndType.typeFor({}))", arg));
    String args = Joiner.on("\n  ").join(argEntries);
    String expected = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          private static final Set<String> WRITABLE_PROPERTIES = ImmutableSet.<String>builder()
            .add("property")
            .build();

          private static final Set<String> PROPERTIES = ImmutableSet.<String>builder()
            .addAll(WRITABLE_PROPERTIES)
            .build();

          private static final Set<String> ALL_PROPERTIES = ImmutableSet.<String>builder()
            .addAll(PROPERTIES)
            .build();

          private static final Map<String, ValueType> PROPERTY_TYPES = ImmutableMap.<String, ValueType>builder()
            .put("property", ValueAndType.parameterizedTypeFor({}.class, ImmutableList.<ValueType>builder()
              {}
              .build()))
            .build();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#property", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("property")
          public abstract {} property();

          public abstract MyModel withProperty({} property);

          @Override
          @Nullable
          @SuppressWarnings({ "unchecked" })
          public <V> V getTopLevel(String name) {
            return (V) switch(name) {
              case "property" -> property();
              default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
            }
            ;
          }

          @Override
          @Nonnull
          @SuppressWarnings({ "unchecked", "cast" })
          public <V> MyModel withTopLevel(String name, V value) {
            return switch(name) {
              case "property" -> withProperty(PROPERTY_TYPES.get("property").cast(value));
              default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
            }
            ;
          }

          @Override
          @Nonnull
          public Set<String> propertyNames() {
            return PROPERTIES;
          }

          @Override
          @Nonnull
          public Set<String> propertyNamesAndAliases() {
            return ALL_PROPERTIES;
          }

          @Override
          @Nonnull
          public Set<String> writablePropertyNames() {
            return WRITABLE_PROPERTIES;
          }

          @Override
          @Nonnull
          public Iterable<Map.Entry<String, Object>> entries() {
            var entries = ImmutableList.<Map.Entry<String, Object>>builder();
            entries.add(new AbstractMap.SimpleImmutableEntry<>("property", property()));
            return entries.build();
          }
        }
        """, accessByNameImports(imports), defaultGeneratedModelAnnotations(), rawType, args, type, withType);
    String source = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        {}

        @Model
        public interface MyModel extends PropertyBasedObject<MyModel> {
          @Nonnull
          @Model.Property(singletonBehaviour = Model.SingletonBehaviour.DENY)
          {} property();
        }
        """,
        imports(ImmutableSet.<String>builder()
                    .add("dev.apres.scaffolding.model.annotation.Model")
                    .add("dev.apres.scaffolding.property.PropertyBasedObject")
                    .add("javax.annotation.Nonnull")
                    .addAll(imports)
                    .build()),
        type
    );
    // compile with the immutable processor as well to make sure that the with* method signatures are correct
    Truth.assert_()
        .about(JavaSourcesSubjectFactory.javaSources())
        .that(List.of(source(source)))
        .processedWith(new ModelProcessor(), new ProxyProcessor())
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testWithAnyProperty() throws Exception {
    String expected = expectedWithAny(EMPTY, "Object", "?");
    compile(source(sourceWithAny("Object", EMPTY)))
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testAnyOnTransientMapPropertyWithNonObjectValues() throws Exception {
    String expected = expectedWithAny("@Value.Auxiliary\n", "String", "? extends String");
    compile(source(sourceWithAny("String", "@Model.Transient")))
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testAnyOnLazyMapProperty() throws Exception {
    String expected = """
                      package dev.apres.scaffolding.model.generator.test;

                      import com.fasterxml.jackson.annotation.JsonIgnore;
                      import com.fasterxml.jackson.annotation.JsonProperty;
                      import com.fasterxml.jackson.databind.annotation.JsonSerialize;
                      import com.google.common.collect.ImmutableList;
                      import com.google.common.collect.ImmutableMap;
                      import com.google.common.collect.ImmutableSet;
                      import dev.apres.scaffolding.property.PropertyResolver;
                      import dev.apres.scaffolding.type.ValueAndType;
                      import dev.apres.scaffolding.type.ValueType;
                      import java.lang.Iterable;
                      import java.lang.Object;
                      import java.lang.Override;
                      import java.lang.String;
                      import java.lang.SuppressWarnings;
                      import java.util.AbstractMap;
                      import java.util.Map;
                      import java.util.Set;
                      import javax.annotation.Nonnull;
                      import javax.annotation.Nullable;
                      import javax.annotation.processing.Generated;
                      import org.immutables.value.Value;

                      @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel", "dev.apres.scaffolding.model.generator.ModelProcessor" })
                      @Value.Immutable(
                          lazyhash = true
                      )
                      @Value.Style(
                          get = {},
                          set = "with*",
                          typeAbstract = "_*_Model",
                          typeImmutable = "_*",
                          passAnnotations = { Nullable.class, Nonnull.class },
                          visibility = Value.Style.ImplementationVisibility.SAME,
                          builderVisibility = Value.Style.BuilderVisibility.SAME,
                          depluralize = true,
                          depluralizeDictionary = {  },
                          redactedMask = "***"
                      )
                      @JsonSerialize
                      public abstract class _MyModel_Model implements MyModel {
                        private static final Set<String> WRITABLE_PROPERTIES = ImmutableSet.<String>builder()
                          .add("str")
                          .build();

                        private static final Set<String> PROPERTIES = ImmutableSet.<String>builder()
                          .addAll(WRITABLE_PROPERTIES)
                          .build();

                        private static final Set<String> ALL_PROPERTIES = ImmutableSet.<String>builder()
                          .addAll(PROPERTIES)
                          .build();

                        private static final Map<String, ValueType> PROPERTY_TYPES = ImmutableMap.<String, ValueType>builder()
                          .put("str", ValueAndType.typeFor(String.class))
                          .put("any", ValueAndType.parameterizedTypeFor(Map.class, ImmutableList.<ValueType>builder()
                            .add(ValueAndType.typeFor(String.class))
                            .add(ValueAndType.typeFor(String.class))
                            .build()))
                          .build();

                        @Override
                        @Generated({
                          "dev.apres.scaffolding.model.generator.test.MyModel#str",
                          "dev.apres.scaffolding.model.generator.ModelProcessor"
                        })
                        @Nonnull
                        @JsonProperty("str")
                        public abstract String str();

                        @Override
                        @Generated({
                          "dev.apres.scaffolding.model.generator.test.MyModel#any",
                          "dev.apres.scaffolding.model.generator.ModelProcessor"
                        })
                        @Nonnull
                        @Value.Lazy
                        @JsonIgnore
                        public Map<String, String> any() {
                          return MyModel.super.any();
                        }

                        public abstract MyModel withStr(String str);

                        @Override
                        @Nullable
                        @SuppressWarnings({ "unchecked" })
                        public <V> V getTopLevel(String name) {
                          return (V) switch(name) {
                            case "str" -> str();
                            case "any" -> any();
                            default -> any().get(name);
                          }
                          ;
                        }

                        @Override
                        @Nonnull
                        @SuppressWarnings({ "unchecked", "cast" })
                        public <V> MyModel withTopLevel(String name, V value) {
                          return switch(name) {
                            case "str" -> withStr(PROPERTY_TYPES.get("str").cast(value));
                            default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
                          }
                          ;
                        }

                        @Override
                        @Nonnull
                        public Set<String> propertyNames() {
                          return ImmutableSet.<String>builder()
                              .addAll(PROPERTIES)
                              .addAll(any().keySet())
                              .build();
                        }

                        @Override
                        @Nonnull
                        public Set<String> propertyNamesAndAliases() {
                          return ImmutableSet.<String>builder()
                              .addAll(ALL_PROPERTIES)
                              .addAll(any().keySet())
                              .build();
                        }

                        @Override
                        @Nonnull
                        public Set<String> writablePropertyNames() {
                          return ImmutableSet.<String>builder()
                              .addAll(WRITABLE_PROPERTIES)
                              .addAll(any().keySet())
                              .build();
                        }

                        @Override
                        @Nonnull
                        public Iterable<Map.Entry<String, Object>> entries() {
                          var entries = ImmutableList.<Map.Entry<String, Object>>builder();
                          entries.add(new AbstractMap.SimpleImmutableEntry<>("str", str()));
                          for (Map.Entry<String, ?> entry : any().entrySet()) {
                            entries.add(new AbstractMap.SimpleImmutableEntry<>(entry.getKey(), entry.getValue()));
                          }
                          return entries.build();
                        }
                      }
                      """;
    compile(source(
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;
        import dev.apres.scaffolding.property.PropertyBasedObject;
        import javax.annotation.Nonnull;
        import java.util.Map;

        @Model
        public interface MyModel extends PropertyBasedObject<MyModel> {
          @Nonnull
          String str();

          @Nonnull
          @Model.Property(usage = Model.PropertyUsage.ANY, type = Model.PropertyType.LAZY)
          default Map<String, String> any() {
            return Map.of();
          }
        }
        """))
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testWithReadOnlyProperty() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          private static final Set<String> WRITABLE_PROPERTIES = ImmutableSet.<String>builder()
            .add("str")
            .build();

          private static final Set<String> PROPERTIES = ImmutableSet.<String>builder()
            .addAll(WRITABLE_PROPERTIES)
            .add("other")
            .build();

          private static final Set<String> ALL_PROPERTIES = ImmutableSet.<String>builder()
            .addAll(PROPERTIES)
            .build();

          private static final Map<String, ValueType> PROPERTY_TYPES = ImmutableMap.<String, ValueType>builder()
            .put("str", ValueAndType.typeFor(String.class))
            .put("other", ValueAndType.typeFor(String.class))
            .build();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#other", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("other")
          public abstract String other();

          {}
        }
        """, packageAndImports(), defaultGeneratedModelAnnotations(), readOnlyImpl());
    compile(source("""
                   package dev.apres.scaffolding.model.generator.test;

                   import dev.apres.scaffolding.model.annotation.Model;
                   import dev.apres.scaffolding.property.PropertyBasedObject;
                   import javax.annotation.Nonnull;

                   @Model
                   public interface MyModel extends PropertyBasedObject<MyModel> {
                     @Nonnull
                     String str();

                     @Nonnull
                     @Model.Property(usage = Model.PropertyUsage.READ_ONLY)
                     String other();
                   }
                   """))
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testWithNonAccessibleProperty() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          {}

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#other", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("other")
          public abstract String other();

          {}
        }
        """, packageAndImports(), defaultGeneratedModelAnnotations(), constantsAndStr(), methodImpl());
    compile(source("""
                   package dev.apres.scaffolding.model.generator.test;

                   import dev.apres.scaffolding.model.annotation.Model;
                   import dev.apres.scaffolding.property.PropertyBasedObject;
                   import javax.annotation.Nonnull;

                   @Model
                   public interface MyModel extends PropertyBasedObject<MyModel> {
                     @Nonnull
                     String str();

                     @Nonnull
                     @Model.Property(usage = Model.PropertyUsage.NONE)
                     String other();
                   }
                   """))
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testWithoutAnyAccessibleProperty() throws Exception {
    String expected = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.annotation.JsonProperty;
        import com.fasterxml.jackson.databind.annotation.JsonSerialize;
        import com.google.common.collect.ImmutableList;
        import com.google.common.collect.ImmutableMap;
        import com.google.common.collect.ImmutableSet;
        import dev.apres.scaffolding.property.PropertyResolver;
        import dev.apres.scaffolding.type.ValueType;
        import java.lang.Iterable;
        import java.lang.Object;
        import java.lang.Override;
        import java.lang.String;
        import java.lang.SuppressWarnings;
        import java.util.Map;
        import java.util.Set;
        import javax.annotation.Nonnull;
        import javax.annotation.Nullable;
        import javax.annotation.processing.Generated;
        import org.immutables.value.Value;

        {}
        public abstract class _MyModel_Model implements MyModel {
          private static final Set<String> WRITABLE_PROPERTIES = ImmutableSet.<String>builder()
            .build();

          private static final Set<String> PROPERTIES = ImmutableSet.<String>builder()
            .addAll(WRITABLE_PROPERTIES)
            .build();

          private static final Set<String> ALL_PROPERTIES = ImmutableSet.<String>builder()
            .addAll(PROPERTIES)
            .build();

          private static final Map<String, ValueType> PROPERTY_TYPES = ImmutableMap.<String, ValueType>builder()
            .build();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();

          @Override
          @Nullable
          @SuppressWarnings({ "unchecked" })
          public <V> V getTopLevel(String name) {
            throw PropertyResolver.INSTANCE.unknown(name, getClass());
          }

          @Override
          @Nonnull
          @SuppressWarnings({ "unchecked", "cast" })
          public <V> MyModel withTopLevel(String name, V value) {
            throw PropertyResolver.INSTANCE.unknown(name, getClass());
          }

          @Override
          @Nonnull
          public Set<String> propertyNames() {
            return PROPERTIES;
          }

          @Override
          @Nonnull
          public Set<String> propertyNamesAndAliases() {
            return ALL_PROPERTIES;
          }

          @Override
          @Nonnull
          public Set<String> writablePropertyNames() {
            return WRITABLE_PROPERTIES;
          }

          @Override
          @Nonnull
          public Iterable<Map.Entry<String, Object>> entries() {
            var entries = ImmutableList.<Map.Entry<String, Object>>builder();
            return entries.build();
          }
        }
        """, defaultGeneratedModelAnnotations(), constantsAndStr());
    compile(source("""
                   package dev.apres.scaffolding.model.generator.test;

                   import dev.apres.scaffolding.model.annotation.Model;
                   import dev.apres.scaffolding.property.PropertyBasedObject;
                   import javax.annotation.Nonnull;

                   @Model
                   public interface MyModel extends PropertyBasedObject<MyModel> {
                     @Nonnull
                     @Model.Property(usage = Model.PropertyUsage.NONE)
                     String str();
                   }
                   """))
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testParameterizedPropertyFromParentModel() throws Exception {
    compile(
        javaFile("MyParentModel", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  import java.lang.Number;
                                  import java.util.Map;

                                  interface MyParentModel<T extends Number> {
                                    Map<String, T> children();
                                  }
                                  """),
        source("""
               package dev.apres.scaffolding.model.generator.test;

               import dev.apres.scaffolding.model.annotation.Model;
               import dev.apres.scaffolding.property.PropertyBasedObject;
               import javax.annotation.Nonnull;

               @Model
               public interface MyModel  extends MyParentModel<Integer>, PropertyBasedObject<MyModel> {
                 @Nonnull
                 String str();
               }
               """)
    )
        .compilesWithoutError()
        .and()
        .generatesSources(expected(genericExpected()));
  }

  @Test
  void testGenericPropertyFromParentModel() throws Exception {
    compile(
        javaFile("MyParentModel", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  interface MyParentModel<T> {
                                    T children();
                                  }
                                  """),
        source("""
               package dev.apres.scaffolding.model.generator.test;

               import dev.apres.scaffolding.model.annotation.Model;
               import dev.apres.scaffolding.property.PropertyBasedObject;
               import java.util.Map;
               import javax.annotation.Nonnull;

               @Model
               public interface MyModel  extends MyParentModel<Map<String, Integer>>, PropertyBasedObject<MyModel> {
                 @Nonnull
                 String str();
               }
               """)
    )
        .compilesWithoutError()
        .and()
        .generatesSources(expected(genericExpected()));
  }

  @ParameterizedTest
  @ValueSource(strings = { "byte", "short", "int", "long", "float", "double", "boolean", "char" })
  void testPrimitives(String type) throws Exception {
    String boxedType = "int".equals(type)
                       ? "Integer"
                       : "char".equals(type)
                         ? "Character"
                         : StringUtils.capitalize(type);
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          {}

          {}
        }
        """,
        packageAndImports(ImmutableList.<String>builder()
                              .addAll(commonImports())
                              .add("java.lang." + boxedType)
                              .build()),
        defaultGeneratedModelAnnotations(),
        constantsAndProperty("value", type, ""),
        methodImpl("value", type, Messages.format("({}) ", boxedType))
    );
    compile(source(Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;
        import dev.apres.scaffolding.property.PropertyBasedObject;
        import javax.annotation.Nonnull;

        @Model
        public interface MyModel extends PropertyBasedObject<MyModel> {
          @Nonnull
          {} value();
        }
        """, type)))
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  private List<String> commonImports() {
    return List.of(
        "com.fasterxml.jackson.annotation.JsonProperty",
        "com.fasterxml.jackson.databind.annotation.JsonSerialize",
        "com.google.common.collect.ImmutableList",
        "com.google.common.collect.ImmutableMap",
        "com.google.common.collect.ImmutableSet",
        "dev.apres.scaffolding.property.PropertyResolver",
        "dev.apres.scaffolding.type.ValueAndType",
        "dev.apres.scaffolding.type.ValueType",
        "java.lang.Iterable",
        "java.lang.Object",
        "java.lang.Override",
        "java.lang.String",
        "java.lang.SuppressWarnings",
        "java.util.AbstractMap",
        "java.util.Map",
        "java.util.Set",
        "javax.annotation.Nonnull",
        "javax.annotation.Nullable",
        "javax.annotation.processing.Generated",
        "org.immutables.value.Value"
    );
  }

  private String packageAndImports() {
    return packageAndImports(commonImports());
  }

  private String packageAndImports(List<String> imports) {
    return Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        {}
        """, imports(imports));
  }

  private String constantsAndStr() {
    return constantsAndProperty("str", "String", "@Nonnull\n");
  }

  private String constantsAndProperty(String name, String type, String nonNull) {
    return Messages.format(
        """
        private static final Set<String> WRITABLE_PROPERTIES = ImmutableSet.<String>builder()
          .add("{}")
          .build();

        private static final Set<String> PROPERTIES = ImmutableSet.<String>builder()
          .addAll(WRITABLE_PROPERTIES)
          .build();

        private static final Set<String> ALL_PROPERTIES = ImmutableSet.<String>builder()
          .addAll(PROPERTIES)
          .build();

        private static final Map<String, ValueType> PROPERTY_TYPES = ImmutableMap.<String, ValueType>builder()
            .put("{}", ValueAndType.typeFor({}.class))
            .build();

        @Override
        @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#{}", "dev.apres.scaffolding.model.generator.ModelProcessor" })
        {}@JsonProperty("{}")
        public abstract {} {}();
        """, name, name, type, name, nonNull, name, type, name);
  }

  private String readOnlyImpl() {
    return """
           public abstract MyModel withStr(String str);

           @Override
           @Nullable
           @SuppressWarnings({ "unchecked" })
           public <V> V getTopLevel(String name) {
             return (V) switch(name) {
               case "str" -> str();
               case "other" -> other();
               default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
             }
             ;
           }

           @Override
           @Nonnull
           @SuppressWarnings({ "unchecked", "cast" })
           public <V> MyModel withTopLevel(String name, V value) {
             return switch(name) {
               case "str" -> withStr(PROPERTY_TYPES.get("str").cast(value));
               default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
             }
             ;
           }

           @Override
           @Nonnull
           public Set<String> propertyNames() {
             return PROPERTIES;
           }

           @Override
           @Nonnull
           public Set<String> propertyNamesAndAliases() {
             return ALL_PROPERTIES;
           }

           @Override
           @Nonnull
           public Set<String> writablePropertyNames() {
             return WRITABLE_PROPERTIES;
           }

           @Override
           @Nonnull
           public Iterable<Map.Entry<String, Object>> entries() {
             var entries = ImmutableList.<Map.Entry<String, Object>>builder();
             entries.add(new AbstractMap.SimpleImmutableEntry<>("str", str()));
             entries.add(new AbstractMap.SimpleImmutableEntry<>("other", other()));
             return entries.build();
           }
           """;
  }

  private String methodImpl() {
    return methodImpl("str", "String", "");
  }

  private String methodImpl(String name, String type, String cast) {
    return Messages.format(
        """
        public abstract MyModel with{}({} {});

        @Override
        @Nullable
        @SuppressWarnings({ "unchecked" })
        public <V> V getTopLevel(String name) {
          return (V) switch(name) {
            case "{}" -> {}{}();
            default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
          }
          ;
        }

        @Override
        @Nonnull
        @SuppressWarnings({ "unchecked", "cast" })
        public <V> MyModel withTopLevel(String name, V value) {
          return switch(name) {
            case "{}" -> with{}(PROPERTY_TYPES.get("{}").cast(value));
            default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
          }
          ;
        }

        @Override
        @Nonnull
        public Set<String> propertyNames() {
          return PROPERTIES;
        }

        @Override
        @Nonnull
        public Set<String> propertyNamesAndAliases() {
          return ALL_PROPERTIES;
        }

        @Override
        @Nonnull
        public Set<String> writablePropertyNames() {
          return WRITABLE_PROPERTIES;
        }

        @Override
        @Nonnull
        public Iterable<Map.Entry<String, Object>> entries() {
          var entries = ImmutableList.<Map.Entry<String, Object>>builder();
          entries.add(new AbstractMap.SimpleImmutableEntry<>("{}", {}()));
          return entries.build();
        }
        """, StringUtils.capitalize(name), type, name, name, cast, name, name, StringUtils.capitalize(name), name, name, name);
  }

  private String sourceWithAny(String valueType, String annotation) {
    return Messages.format("""
                           package dev.apres.scaffolding.model.generator.test;

                           import dev.apres.scaffolding.model.annotation.Model;
                           import dev.apres.scaffolding.property.PropertyBasedObject;
                           import javax.annotation.Nonnull;
                           import java.util.Map;

                           @Model
                           public interface MyModel extends PropertyBasedObject<MyModel> {
                             @Nonnull
                             String str();

                             @Nonnull
                             @Model.Property(usage = Model.PropertyUsage.ANY)
                             {}
                             Map<String, {}> any();
                           }
                           """, annotation, valueType);
  }

  private String expectedWithAny(String annotation, String valueType, String valueWildcard) {
    return Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.annotation.JsonAnyGetter;
        import com.fasterxml.jackson.annotation.JsonProperty;
        import com.fasterxml.jackson.databind.annotation.JsonSerialize;
        import com.google.common.collect.ImmutableList;
        import com.google.common.collect.ImmutableMap;
        import com.google.common.collect.ImmutableSet;
        import dev.apres.scaffolding.type.ValueAndType;
        import dev.apres.scaffolding.type.ValueType;
        import java.lang.Iterable;
        import java.lang.Object;
        import java.lang.Override;
        import java.lang.String;
        import java.lang.SuppressWarnings;
        import java.util.AbstractMap;
        import java.util.Map;
        import java.util.Set;
        import javax.annotation.Nonnull;
        import javax.annotation.Nullable;
        import javax.annotation.processing.Generated;
        import org.immutables.value.Value;

        {}
        public abstract class _MyModel_Model implements MyModel {
          private static final Set<String> WRITABLE_PROPERTIES = ImmutableSet.<String>builder()
            .add("str")
            .build();

          private static final Set<String> PROPERTIES = ImmutableSet.<String>builder()
            .addAll(WRITABLE_PROPERTIES)
            .build();

          private static final Set<String> ALL_PROPERTIES = ImmutableSet.<String>builder()
            .addAll(PROPERTIES)
            .build();

          private static final Map<String, ValueType> PROPERTY_TYPES = ImmutableMap.<String, ValueType>builder()
            .put("str", ValueAndType.typeFor(String.class))
            .put("any", ValueAndType.parameterizedTypeFor(Map.class, ImmutableList.<ValueType>builder()
              .add(ValueAndType.typeFor(String.class))
              .add(ValueAndType.typeFor({}.class))
            .build()))
            .build();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#any", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          {}@JsonAnyGetter
          public abstract Map<String, {}> any();

          public abstract MyModel withStr(String str);

          public abstract MyModel withAny(Map<String, {}> any);

          @Override
          @Nullable
          @SuppressWarnings({ "unchecked" })
          public <V> V getTopLevel(String name) {
            return (V) switch(name) {
              case "str" -> str();
              case "any" -> any();
              default -> any().get(name);
            }
            ;
          }

          @Override
          @Nonnull
          @SuppressWarnings({ "unchecked", "cast" })
          public <V> MyModel withTopLevel(String name, V value) {
            return switch(name) {
              case "str" -> withStr(PROPERTY_TYPES.get("str").cast(value));
              case "any" -> withAny(PROPERTY_TYPES.get("any").cast(value));
              default -> (MyModel) with("any." + name, value);
            }
            ;
          }

          @Override
          @Nonnull
          public Set<String> propertyNames() {
            return ImmutableSet.<String>builder()
                .addAll(PROPERTIES)
                .addAll(any().keySet())
                .build();
          }

          @Override
          @Nonnull
          public Set<String> propertyNamesAndAliases() {
            return ImmutableSet.<String>builder()
                .addAll(ALL_PROPERTIES)
                .addAll(any().keySet())
                .build();
          }

          @Override
          @Nonnull
          public Set<String> writablePropertyNames() {
            return ImmutableSet.<String>builder()
                .addAll(WRITABLE_PROPERTIES)
                .addAll(any().keySet())
                .build();
          }

          @Override
          @Nonnull
          public Iterable<Map.Entry<String, Object>> entries() {
            var entries = ImmutableList.<Map.Entry<String, Object>>builder();
            entries.add(new AbstractMap.SimpleImmutableEntry<>("str", str()));
            for (Map.Entry<String, ?> entry : any().entrySet()) {
              entries.add(new AbstractMap.SimpleImmutableEntry<>(entry.getKey(), entry.getValue()));
            }
            return entries.build();
          }
        }
        """, defaultGeneratedModelAnnotations(), valueType, annotation, valueType, valueWildcard, valueWildcard);
  }

  private String genericExpected() {
    return Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.annotation.JsonProperty;
        import com.fasterxml.jackson.databind.annotation.JsonSerialize;
        import com.google.common.collect.ImmutableList;
        import com.google.common.collect.ImmutableMap;
        import com.google.common.collect.ImmutableSet;
        import dev.apres.scaffolding.property.PropertyResolver;
        import dev.apres.scaffolding.type.ValueAndType;
        import dev.apres.scaffolding.type.ValueType;
        import java.lang.Integer;
        import java.lang.Iterable;
        import java.lang.Object;
        import java.lang.Override;
        import java.lang.String;
        import java.lang.SuppressWarnings;
        import java.util.AbstractMap;
        import java.util.Map;
        import java.util.Set;
        import javax.annotation.Nonnull;
        import javax.annotation.Nullable;
        import javax.annotation.processing.Generated;
        import org.immutables.value.Value;

        {}
        public abstract class _MyModel_Model implements MyModel {
          private static final Set<String> WRITABLE_PROPERTIES = ImmutableSet.<String>builder()
            .add("str")
            .add("children")
            .build();

          private static final Set<String> PROPERTIES = ImmutableSet.<String>builder()
            .addAll(WRITABLE_PROPERTIES)
            .build();

          private static final Set<String> ALL_PROPERTIES = ImmutableSet.<String>builder()
            .addAll(PROPERTIES)
            .build();

          private static final Map<String, ValueType> PROPERTY_TYPES = ImmutableMap.<String, ValueType>builder()
            .put("str", ValueAndType.typeFor(String.class))
            .put("children", ValueAndType.parameterizedTypeFor(Map.class, ImmutableList.<ValueType>builder()
              .add(ValueAndType.typeFor(String.class))
              .add(ValueAndType.typeFor(Integer.class))
              .build()))
            .build();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyParentModel#children", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("children")
          public abstract Map<String, Integer> children();

          public abstract MyModel withStr(String str);

          public abstract MyModel withChildren(Map<String, ? extends Integer> children);

          @Override
          @Nullable
          @SuppressWarnings({ "unchecked" })
          public <V> V getTopLevel(String name) {
            return (V) switch(name) {
              case "str" -> str();
              case "children" -> children();
              default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
            }
            ;
          }

          @Override
          @Nonnull
          @SuppressWarnings({ "unchecked", "cast" })
          public <V> MyModel withTopLevel(String name, V value) {
            return switch(name) {
              case "str" -> withStr(PROPERTY_TYPES.get("str").cast(value));
              case "children" -> withChildren(PROPERTY_TYPES.get("children").cast(value));
              default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
            }
            ;
          }

          @Override
          @Nonnull
          public Set<String> propertyNames() {
            return PROPERTIES;
          }

          @Override
          @Nonnull
          public Set<String> propertyNamesAndAliases() {
            return ALL_PROPERTIES;
          }

          @Override
          @Nonnull
          public Set<String> writablePropertyNames() {
            return WRITABLE_PROPERTIES;
          }

          @Override
          @Nonnull
          public Iterable<Map.Entry<String, Object>> entries() {
            var entries = ImmutableList.<Map.Entry<String, Object>>builder();
            entries.add(new AbstractMap.SimpleImmutableEntry<>("str", str()));
            entries.add(new AbstractMap.SimpleImmutableEntry<>("children", children()));
            return entries.build();
          }
        }
        """, defaultGeneratedModelAnnotations());
  }

  private String accessByNameImports(List<String> extra) {
    return imports(ImmutableSet.<String>builder()
                       .add("com.fasterxml.jackson.annotation.JsonProperty")
                       .add("com.fasterxml.jackson.databind.annotation.JsonSerialize")
                       .add("com.google.common.collect.ImmutableList")
                       .add("com.google.common.collect.ImmutableMap")
                       .add("com.google.common.collect.ImmutableSet")
                       .add("dev.apres.scaffolding.property.PropertyResolver")
                       .add("dev.apres.scaffolding.type.ValueAndType")
                       .add("dev.apres.scaffolding.type.ValueType")
                       .add("java.lang.Iterable")
                       .add("java.lang.Object")
                       .add("java.lang.Override")
                       .add("java.lang.String")
                       .add("java.lang.SuppressWarnings")
                       .add("java.util.AbstractMap")
                       .add("java.util.Map")
                       .add("java.util.Set")
                       .add("javax.annotation.Nonnull")
                       .add("javax.annotation.Nullable")
                       .add("javax.annotation.processing.Generated")
                       .add("org.immutables.value.Value")
                       .addAll(extra)
                       .build());
  }

  private static Stream<Arguments> parameterizedProperties() {
    List<String> finalTypes = List.of("String", "Boolean", "Byte", "Character", "Short", "Integer", "Long", "Float", "Double");
    List<String> collectionTypes = List.of("List", "Set");
    Stream.Builder<Arguments> stream = Stream.builder();
    for (String finalType : finalTypes) {
      for (String collectionType : collectionTypes) {
        stream.add(Arguments.of(
            List.of("java.util." + collectionType, "java.lang." + finalType),
            Messages.format("{}<{}>", collectionType, finalType),
            Messages.format("Iterable<{}>", finalType),
            "Iterable",
            List.of(Messages.format("{}.class", finalType))
        ));
      }
    }

    for (String collectionType : collectionTypes) {
      stream.add(Arguments.of(
          List.of("java.util." + collectionType),
          Messages.format("{}<MyModel>", collectionType),
          "Iterable<? extends MyModel>",
          "Iterable",
          List.of("MyModel.class")
      ));
      stream.add(Arguments.of(
          List.of("java.util." + collectionType),
          Messages.format("{}<Object>", collectionType),
          "Iterable<?>",
          "Iterable",
          List.of("Object.class")
      ));
    }

    for (String finalType : finalTypes) {
      stream.add(Arguments.of(
          List.of("java.util.Map", "java.lang." + finalType),
          Messages.format("Map<String, {}>", finalType),
          Messages.format("Map<String, ? extends {}>", finalType),
          "Map",
          List.of("String.class", Messages.format("{}.class", finalType))
      ));
      stream.add(Arguments.of(
          List.of("java.util.Map", "java.lang." + finalType),
          Messages.format("Map<{}, String>", finalType),
          Messages.format("Map<{}, ? extends String>", finalType),
          "Map",
          List.of(Messages.format("{}.class", finalType), "String.class")
      ));
    }

    stream.add(Arguments.of(
        List.of("java.util.Map"),
        "Map<String, MyModel>",
        "Map<String, ? extends MyModel>",
        "Map",
        List.of("String.class", "MyModel.class")
    ));
    stream.add(Arguments.of(
        List.of("java.util.Map"),
        "Map<String, Object>",
        "Map<String, ?>",
        "Map",
        List.of("String.class", "Object.class")
    ));

    stream.add(Arguments.of(
        List.of("java.util.Map"),
        "Map<MyModel, String>",
        "Map<? extends MyModel, ? extends String>",
        "Map",
        List.of("MyModel.class", "String.class")
    ));
    stream.add(Arguments.of(
        List.of("java.util.Map"),
        "Map<Object, String>",
        "Map<?, ? extends String>",
        "Map",
        List.of("Object.class", "String.class")
    ));

    return stream.build();
  }

}
