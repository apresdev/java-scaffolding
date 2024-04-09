package dev.apres.commons.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.commons.message.Messages;

class IgnoreModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testIgnore() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.commons.model.generator.test.MyModel#str", "dev.apres.commons.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();
        }
        """, defaultPackageAndImports(), defaultGeneratedModelAnnotations());
    compileSimple("""
                  package dev.apres.commons.model.generator.test;

                  import dev.apres.commons.model.annotation.Model;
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
