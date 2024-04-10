package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import dev.apres.scaffolding.message.Messages;

class EqualsHashCodeToStringModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testOverrideToString() throws Exception {
    compileSimple(
        """
        package dev.apres.scaffolding.model.generator.test;

        import javax.annotation.Nonnull;
        import dev.apres.scaffolding.model.annotation.Model;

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
              @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
              @Nonnull
              @JsonProperty("str")
              public abstract String str();

              @Override
              @Generated({
                "dev.apres.scaffolding.model.generator.test.MyModel#myToString()",
                "dev.apres.scaffolding.model.generator.ModelProcessor"
              })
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
        package dev.apres.scaffolding.model.generator.test;

        import javax.annotation.Nonnull;
        import dev.apres.scaffolding.model.annotation.Model;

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
            package dev.apres.scaffolding.model.generator.test;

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
              @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
              @Nonnull
              @JsonProperty("str")
              public abstract String str();

              @Override
              @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#myEquals(java.lang.Object)", \
            "dev.apres.scaffolding.model.generator.ModelProcessor" })
              public boolean equals(Object other) {
                return MyModel.super.myEquals(other)
              }

              @Override
              @Generated({
                "dev.apres.scaffolding.model.generator.test.MyModel#myHashCode()",
                "dev.apres.scaffolding.model.generator.ModelProcessor"
              })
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
                            package dev.apres.scaffolding.model.generator.test;

                            import dev.apres.scaffolding.model.annotation.Model;

                            @Model
                            public interface MyModel {
                              {}
                            }
                            """, method)
    ).compilesWithoutError()
        .withWarningCount(3)
        .withWarningContaining("""
                               equals and hashCode methods should always be overridden together to respect their contract, \
                               only one of them is overridden in dev.apres.scaffolding.model.generator.test.MyModel""");
  }

}
