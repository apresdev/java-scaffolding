package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import dev.apres.scaffolding.message.Messages;

class NullabilityModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testNullableProperty() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nullable
          @JsonProperty("str")
          public abstract String str();
        }
        """, defaultPackageAndImports(), defaultGeneratedModelAnnotations());
    compileSimple("""
                  package dev.apres.scaffolding.model.generator.test;

                  import dev.apres.scaffolding.model.annotation.Model;
                  import javax.annotation.Nullable;

                  @Model
                  public interface MyModel {
                    @Nullable
                    String str();
                  }
                  """, expected);
  }

  @Test
  void testMissingNullabilityAnnotation() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();
        }
        """, defaultPackageAndImports(), defaultGeneratedModelAnnotations());
    compile("""
            package dev.apres.scaffolding.model.generator.test;

            import dev.apres.scaffolding.model.annotation.Model;

            @Model
            public interface MyModel {
              String str();
            }
            """)
        .compilesWithoutError()
        .withWarningCount(2)
        .withWarningContaining(NO_PROC_FOR_ANNOT)
        .and()
        .withWarningContaining("""
                               dev.apres.scaffolding.model.generator.test.MyModel#str() doesn't define @Nonnull or @Nullable, \
                               it is recommended to explicitly declare it for all model properties. Assuming @Nonnull""")
        .and()
        .and()
        .generatesSources(expected(expected));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
          "boolean",
          "byte",
          "char",
          "short",
          "int",
          "long",
          "float",
          "double"
      }
  )
  void testNonNullPrimitives(String primitive) throws Exception {
    String expected = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.annotation.JsonProperty;
        import com.fasterxml.jackson.databind.annotation.JsonSerialize;
        import java.lang.Override;
        import javax.annotation.Nonnull;
        import javax.annotation.Nullable;
        import javax.annotation.processing.Generated;
        import org.immutables.value.Value;

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#primitive", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @JsonProperty("primitive")
          public abstract {} primitive();
        }
        """, defaultGeneratedModelAnnotations(), primitive);
    compile(Messages.format("""
                            package dev.apres.scaffolding.model.generator.test;

                            import dev.apres.scaffolding.model.annotation.Model;
                            import javax.annotation.Nullable;

                            @Model
                            public interface MyModel {
                              {} primitive();
                            }
                            """, primitive))
        .compilesWithoutError()
        .withWarningCount(1)
        .withWarningContaining(NO_PROC_FOR_ANNOT)
        .and()
        .and()
        .generatesSources(expected(expected));
  }

}
