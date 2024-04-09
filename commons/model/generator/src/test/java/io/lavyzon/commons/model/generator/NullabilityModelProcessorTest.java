package io.lavyzon.commons.model.generator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import io.lavyzon.commons.message.Messages;

class NullabilityModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testNullableProperty() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#str", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nullable
          @JsonProperty("str")
          public abstract String str();
        }
        """, defaultPackageAndImports(), defaultGeneratedModelAnnotations());
    compileSimple("""
                  package io.lavyzon.commons.model.generator.test;

                  import io.lavyzon.commons.model.annotation.Model;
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
          @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#str", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();
        }
        """, defaultPackageAndImports(), defaultGeneratedModelAnnotations());
    compile("""
            package io.lavyzon.commons.model.generator.test;

            import io.lavyzon.commons.model.annotation.Model;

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
                               io.lavyzon.commons.model.generator.test.MyModel#str() doesn't define @Nonnull or @Nullable, \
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
        package io.lavyzon.commons.model.generator.test;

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
          @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#primitive", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @JsonProperty("primitive")
          public abstract {} primitive();
        }
        """, defaultGeneratedModelAnnotations(), primitive);
    compile(Messages.format("""
                            package io.lavyzon.commons.model.generator.test;

                            import io.lavyzon.commons.model.annotation.Model;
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
