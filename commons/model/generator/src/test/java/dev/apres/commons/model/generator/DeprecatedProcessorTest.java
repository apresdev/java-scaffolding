package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

class DeprecatedProcessorTest extends BaseModelProcessorTest {

  @Test
  void testDeprecated() throws Exception {
    compileSimple(
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;
        import javax.annotation.Nonnull;

        @Model
        public interface MyModel {

          @Nonnull
          @Deprecated
          String str();
        }
        """,
        Messages.format(
            """
            package dev.apres.scaffolding.model.generator.test;

            import com.fasterxml.jackson.annotation.JsonProperty;
            import com.fasterxml.jackson.databind.annotation.JsonSerialize;
            import java.lang.Deprecated;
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
              @Deprecated
              public abstract String str();
            }
            """, defaultGeneratedModelAnnotations())
    );
  }

}
