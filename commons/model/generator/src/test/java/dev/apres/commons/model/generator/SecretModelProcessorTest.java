package io.lavyzon.commons.model.generator;

import org.junit.jupiter.api.Test;

import io.lavyzon.commons.message.Messages;

class SecretModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testSecret() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#str", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nonnull
          @Value.Redacted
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
                    @Model.Secret
                    @Nonnull
                    String str();
                  }
                  """, expected);
  }

  @Test
  void testSecretMask() throws Exception {
    String expected = generatedSource(true, PUBLIC, SAME, EMPTY, "<secret>");
    compileSimple(Messages.format("""
                                  package io.lavyzon.commons.model.generator.test;

                                  import io.lavyzon.commons.model.annotation.Model;
                                  import javax.annotation.Nonnull;

                                  @Model(secretMask= "<secret>")
                                  public interface MyModel {
                                    @Nonnull
                                    String str();
                                  }
                                  """), expected);
  }

}
