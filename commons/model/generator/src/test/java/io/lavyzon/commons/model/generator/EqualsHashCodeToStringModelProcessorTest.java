package io.lavyzon.commons.model.generator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import io.lavyzon.commons.message.Messages;

class EqualsHashCodeToStringModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testOverrideToString() throws Exception {
    compileSimple(
        """
        package io.lavyzon.commons.model.generator.test;

        import javax.annotation.Nonnull;
        import io.lavyzon.commons.model.annotation.Model;

        @Model
        public interface MyModel {
          @Nonnull
          String str();

          @Model.ToString
          default String myToString() {
            return str();
          }
        }
        """,
        Messages.format(
            """
            {}

            {}
            public abstract class _MyModel_Model implements MyModel {
              @Override
              @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#str", "io.lavyzon.commons.model.generator.ModelProcessor" })
              @Nonnull
              @JsonProperty("str")
              public abstract String str();

              @Override
              @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#myToString()", "io.lavyzon.commons.model.generator.ModelProcessor" })
              public String toString() {
                return MyModel.super.myToString()
              }
            }
            """,
            defaultPackageAndImports(), defaultGeneratedModelAnnotations()
        )
    );
  }

  @Test
  void testOverrideEqualsAndHashCode() throws Exception {
    compileSimple(
        """
        package io.lavyzon.commons.model.generator.test;

        import javax.annotation.Nonnull;
        import io.lavyzon.commons.model.annotation.Model;

        @Model
        public interface MyModel {
          @Nonnull
          String str();

          @Model.Equals
          default boolean myEquals(Object other) {
            return false;
          }

          @Model.HashCode
          default int myHashCode() {
            return 1;
          }
        }
        """,
        Messages.format(
            """
            package io.lavyzon.commons.model.generator.test;

            import com.fasterxml.jackson.annotation.JsonProperty;
            import com.fasterxml.jackson.databind.annotation.JsonSerialize;
            import java.lang.Object;
            import java.lang.Override;
            import java.lang.String;
            import javax.annotation.Nonnull;
            import javax.annotation.Nullable;
            import javax.annotation.processing.Generated;
            import org.immutables.value.Value;

            {}
            public abstract class _MyModel_Model implements MyModel {
              @Override
              @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#str", "io.lavyzon.commons.model.generator.ModelProcessor" })
              @Nonnull
              @JsonProperty("str")
              public abstract String str();

              @Override
              @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#myEquals(java.lang.Object)", \
            "io.lavyzon.commons.model.generator.ModelProcessor" })
              public boolean equals(Object other) {
                return MyModel.super.myEquals(other)
              }

              @Override
              @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#myHashCode()", "io.lavyzon.commons.model.generator.ModelProcessor" })
              public int hashCode() {
                return MyModel.super.myHashCode()
              }
            }
            """, defaultGeneratedModelAnnotations()
        )
    );
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
          """
          @Model.Equals
          default boolean myEquals(Object other) {
            return false;
          }
          """,
          """
          @Model.HashCode
          default int myHashCode() {
            return 1;
          }
          """
      }
  )
  void testEqualsOrHashCode(String method) throws Exception {
    compile(Messages.format("""
                            package io.lavyzon.commons.model.generator.test;

                            import io.lavyzon.commons.model.annotation.Model;

                            @Model
                            public interface MyModel {
                              {}
                            }
                            """, method)
    ).compilesWithoutError()
        .withWarningCount(3)
        .withWarningContaining("""
                               equals and hashCode methods should always be overridden together to respect their contract, \
                               only one of them is overridden in io.lavyzon.commons.model.generator.test.MyModel""");
  }

}
