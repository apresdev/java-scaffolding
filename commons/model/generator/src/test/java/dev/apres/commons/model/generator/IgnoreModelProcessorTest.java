package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

class IgnoreModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testIgnore() throws Exception {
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
    compileSimple("""
                  package dev.apres.scaffolding.model.generator.test;

                  import dev.apres.scaffolding.model.annotation.Model;
                  import javax.annotation.Nonnull;

                  @Model
                  public interface MyModel {

                    @Nonnull
                    String str();

                    @Model.Ignore
                    @Nonnull
                    default String other() {
                      return "value";
                    }
                  }
                  """, expected);
  }

}
