package io.lavyzon.commons.model.generator;

import org.junit.jupiter.api.Test;

import io.lavyzon.commons.message.Messages;

class IgnoreModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testIgnore() throws Exception {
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
    compileSimple("""
                  package io.lavyzon.commons.model.generator.test;

                  import io.lavyzon.commons.model.annotation.Model;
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
