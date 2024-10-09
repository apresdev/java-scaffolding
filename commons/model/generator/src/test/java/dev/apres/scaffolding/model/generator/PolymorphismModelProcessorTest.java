package dev.apres.scaffolding.model.generator;

import javax.tools.JavaFileObject;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

class PolymorphismModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testPolymorphicType() throws Exception {
    JavaFileObject contract = javaFile("MyContract", contract(EMPTY));
    JavaFileObject impl1 = javaFile("MyImpl1", modelInterface(1));
    JavaFileObject impl2 = javaFile("MyImpl2", modelInterface(2));

    JavaFileObject expectedImpl1Model = javaFile("_MyImpl1_Model", modelClass(1));
    JavaFileObject expectedImpl1Module = javaFile("_MyImpl1_Module", daggerModule(1));
    JavaFileObject expectedImpl2Model = javaFile("_MyImpl2_Model", modelClass(2));
    JavaFileObject expectedImpl2Module = javaFile("_MyImpl2_Module", daggerModule(2));

    compile(contract, impl1, impl2)
        .compilesWithoutError()
        .withNoteCount(6)
        .and()
        .generatesSources(expectedImpl1Model, expectedImpl2Model, expectedImpl1Module, expectedImpl2Module);

  }

  @Test
  void testPolymorphicNoTypeIdentifier() throws Exception {
    JavaFileObject contract = javaFile("MyContract", contract(EMPTY));
    JavaFileObject impl1 = javaFile("MyImpl1", modelInterface("", 1));
    JavaFileObject impl2 = javaFile("MyImpl2", modelInterface("", 2));

    JavaFileObject expectedImpl1Model = javaFile("_MyImpl1_Model", modelClass(1));
    JavaFileObject expectedImpl2Model = javaFile("_MyImpl2_Model", modelClass(2));

    compile(contract, impl1, impl2)
        .compilesWithoutError()
        .withNoteCount(4)
        .and()
        .generatesSources(expectedImpl1Model, expectedImpl2Model);
  }

  @Test
  void testPolymorphicTypeIdentifierWithoutPolymorphicType() throws Exception {
    JavaFileObject impl = javaFile(
        "MyImpl",
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;
        import javax.annotation.Nonnull;

        @Model(typeIdentifier = "impl")
        interface MyImpl {

          @Nonnull
          String str();

        }
        """
    );

    JavaFileObject expectedModel = javaFile(
        "_MyImpl_Model",
        Messages.format(Messages.format(
            """
            {}

            @Generated({ "dev.apres.scaffolding.model.generator.test.MyImpl", "dev.apres.scaffolding.model.generator.ModelProcessor" })
            {}
            {}
            @JsonSerialize
            abstract class _MyImpl_Model implements MyImpl {
              @Override
              @Generated({ "dev.apres.scaffolding.model.generator.test.MyImpl#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
              @Nonnull
              @JsonProperty("str")
              public abstract String str();
            }
            """, defaultPackageAndImports(), immutableAnnotation(true), styleAnnotation(SAME, EMPTY, SECRET)))
    );

    compile(impl)
        .compilesWithoutError()
        .withWarningCount(3)
        .withWarningContaining("""
                               Polymorphic type identifier specified for dev.apres.scaffolding.model.generator.test.MyImpl, \
                               but it doesn't implement any class annotated with dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo""")
        .and()
        .withNoteCount(2)
        .and()
        .generatesSources(expectedModel);
  }

  @Test
  void testPolymorphicTypeMultipleContracts() throws Exception {
    JavaFileObject contract1 = javaFile("MyContract1", contract("1"));
    JavaFileObject contract2 = javaFile("MyContract2", contract("2"));
    JavaFileObject impl = javaFile(
        "MyImpl",
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;

        @Model(typeIdentifier = "impl")
        interface MyImpl extends MyContract1, MyContract2 {}
        """
    );

    JavaFileObject expectedModel = expected(multipleContractsImpl());
    JavaFileObject expectedModule = javaFile("_MyImpl_Module", multipleContractsModule());

    compile(contract1, contract2, impl)
        .compilesWithoutError()
        .and()
        .generatesSources(expectedModel, expectedModule);

  }

  @Test
  void testPolymorphicTypeMultipleContractsInHierarchy() throws Exception {
    JavaFileObject contract1 = javaFile(
        "MyContract1",
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;
        import javax.annotation.Nonnull;

        @JacksonTypeInfo
        interface MyContract1 extends MyContract2 {
          @Nonnull
          String str1();
        }
        """
    );
    JavaFileObject contract2 = javaFile("MyContract2", contract("2"));
    JavaFileObject contract3 = javaFile(
        "MyContract3",
        """
        package dev.apres.scaffolding.model.generator.test;

        import javax.annotation.Nonnull;

        interface MyContract3 extends MyContract2 {}
        """
    );
    JavaFileObject nonPolymorphicContract = javaFile(
        "MyContract4",
        """
        package dev.apres.scaffolding.model.generator.test;

        import javax.annotation.Nonnull;

        interface MyContract4 {}
        """
    );
    JavaFileObject impl = javaFile(
        "MyImpl",
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;

        @Model(typeIdentifier = "impl")
        interface MyImpl extends MyContract1, MyContract3, MyContract4 {}
        """
    );

    JavaFileObject expectedModel = expected(multipleContractsImpl());
    JavaFileObject expectedModule = javaFile("_MyImpl_Module", multipleContractsModule());

    compile(contract1, contract2, contract3, nonPolymorphicContract, impl)
        .compilesWithoutError()
        .and()
        .generatesSources(expectedModel, expectedModule);

  }

  private String contract(String name) {
    return Messages.format("""
                           package dev.apres.scaffolding.model.generator.test;

                           import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;
                           import javax.annotation.Nonnull;

                           @JacksonTypeInfo
                           interface MyContract{} {
                             @Nonnull
                             String str{}();
                           }
                           """, name, name);
  }

  private String modelInterface(int impl) {
    return modelInterface("impl" + impl, impl);
  }

  private String modelInterface(String typeIdentifier, int impl) {
    return Messages.format("""
                           package dev.apres.scaffolding.model.generator.test;

                           import dev.apres.scaffolding.model.annotation.Model;

                           @Model(typeIdentifier = "{}")
                           interface MyImpl{} extends MyContract {}
                           """, typeIdentifier, impl);
  }

  private String modelClass(int impl) {
    return Messages.format(Messages.format(
        """
        {}

        @Generated({ "dev.apres.scaffolding.model.generator.test.MyImpl{}", "dev.apres.scaffolding.model.generator.ModelProcessor" })
        {}
        {}
        @JsonSerialize
        abstract class _MyImpl{}_Model implements MyImpl{} {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyContract#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();
        }
        """, defaultPackageAndImports(), impl, immutableAnnotation(true), styleAnnotation(SAME, EMPTY, SECRET), impl, impl));
  }

  private String daggerModule(int impl) {
    return Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import dagger.Module;
        import dagger.Provides;
        import dagger.multibindings.IntoSet;
        import dev.apres.scaffolding.serde.polymorphism.PolymorphicBinding;
        import javax.annotation.processing.Generated;

        @Generated({ "dev.apres.scaffolding.model.generator.test.MyImpl{}", "dev.apres.scaffolding.model.generator.ModelProcessor" })
        @Module
        public interface _MyImpl{}_Module {

          @Provides
          @IntoSet
          static PolymorphicBinding provideMyImpl{}MyContractPolymorphicBinding() {
            return PolymorphicBinding.of("impl{}", MyContract.class, MyImpl{}.class);
          }

        }
        """, impl, impl, impl, impl, impl
    );
  }

  private String multipleContractsImpl() {
    return Messages.format(Messages.format(
        """
        {}

        @Generated({ "dev.apres.scaffolding.model.generator.test.MyImpl", "dev.apres.scaffolding.model.generator.ModelProcessor" })
        {}
        {}
        @JsonSerialize
        abstract class _MyImpl_Model implements MyImpl {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyContract1#str1", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str1")
          public abstract String str1();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyContract2#str2", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str2")
          public abstract String str2();
        }
        """, defaultPackageAndImports(), immutableAnnotation(true), styleAnnotation(SAME, EMPTY, SECRET)));
  }

  private String multipleContractsModule() {
    return """
           package dev.apres.scaffolding.model.generator.test;

           import dagger.Module;
           import dagger.Provides;
           import dagger.multibindings.IntoSet;
           import dev.apres.scaffolding.serde.polymorphism.PolymorphicBinding;
           import javax.annotation.processing.Generated;

           @Generated({ "dev.apres.scaffolding.model.generator.test.MyImpl", "dev.apres.scaffolding.model.generator.ModelProcessor" })
           @Module
           public interface _MyImpl_Module {

             @Provides
             @IntoSet
             static PolymorphicBinding provideMyImplMyContract1PolymorphicBinding() {
               return PolymorphicBinding.of("impl", MyContract1.class, MyImpl.class);
             }

             @Provides
             @IntoSet
             static PolymorphicBinding provideMyImplMyContract2PolymorphicBinding() {
               return PolymorphicBinding.of("impl", MyContract2.class, MyImpl.class);
             }

           }
           """;
  }

}
