package dev.apres.commons.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.commons.message.Messages;

class SecretModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testSecret() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.commons.model.generator.test.MyModel#str", "dev.apres.commons.model.generator.ModelProcessor" })
          @Nonnull
          @Value.Redacted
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
                                  package dev.apres.commons.model.generator.test;

                                  import dev.apres.commons.model.annotation.Model;
                                  import javax.annotation.Nonnull;

                                  @Model(secretMask= "<secret>")
                                  public interface MyModel {
                                    @Nonnull
                                    String str();
                                  }
                                  """), expected);
  }

}
