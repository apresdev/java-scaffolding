package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

class JacksonModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testWithCustomSerializationName() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("my_str")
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
                    @Model.Property(name = "my_str")
                    String str();
                  }
                  """, expected);
  }

  @Test
  void testWithoutJackson() throws Exception {
    String expected = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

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
          public abstract String str();
        }
        """, modelAnnotations(true, SAME, EMPTY, SECRET, false));
    compileSimple("""
                  package dev.apres.scaffolding.model.generator.test;

                  import dev.apres.scaffolding.model.annotation.Model;
                  import javax.annotation.Nonnull;

                  @Model(jacksonIntegration = false)
                  public interface MyModel {
                    @Nonnull
                    String str();
                  }
                  """, expected);
  }

  @Test
  void testWithIgnoreProperties() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        @JsonIgnoreProperties(ignoreUnknown = false, value = { "ignore1", "ignore2" })
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("my_str")
          public abstract String str();
        }
        """, packageAndImportsWithJsonIgnoreProperties(), defaultGeneratedModelAnnotations());
    compileSimple("""
                  package dev.apres.scaffolding.model.generator.test;

                  import dev.apres.scaffolding.model.annotation.Model;
                  import javax.annotation.Nonnull;

                  @Model(ignore = { "ignore1", "ignore2" })
                  public interface MyModel {
                    @Nonnull
                    @Model.Property(name = "my_str")
                    String str();
                  }
                  """, expected);
  }

  @Test
  void testWithIgnoreUnknown() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        @JsonIgnoreProperties(ignoreUnknown = true)
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("my_str")
          public abstract String str();
        }
        """, packageAndImportsWithJsonIgnoreProperties(), defaultGeneratedModelAnnotations());
    compileSimple("""
                  package dev.apres.scaffolding.model.generator.test;

                  import dev.apres.scaffolding.model.annotation.Model;
                  import javax.annotation.Nonnull;

                  @Model(ignoreUnknown = true)
                  public interface MyModel {
                    @Nonnull
                    @Model.Property(name = "my_str")
                    String str();
                  }
                  """, expected);
  }

  @Test
  void testWithIgnorePropertiesAndUnknown() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        @JsonIgnoreProperties(ignoreUnknown = true, value = { "ignore1", "ignore2" })
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("my_str")
          public abstract String str();
        }
        """, packageAndImportsWithJsonIgnoreProperties(), defaultGeneratedModelAnnotations());
    compileSimple("""
                  package dev.apres.scaffolding.model.generator.test;

                  import dev.apres.scaffolding.model.annotation.Model;
                  import javax.annotation.Nonnull;

                  @Model(ignore = { "ignore1", "ignore2" }, ignoreUnknown = true)
                  public interface MyModel {
                    @Nonnull
                    @Model.Property(name = "my_str")
                    String str();
                  }
                  """, expected);
  }

  private String packageAndImportsWithJsonIgnoreProperties() {
    return """
           package dev.apres.scaffolding.model.generator.test;

           import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
           import com.fasterxml.jackson.annotation.JsonProperty;
           import com.fasterxml.jackson.databind.annotation.JsonSerialize;
           import java.lang.Override;
           import java.lang.String;
           import javax.annotation.Nonnull;
           import javax.annotation.Nullable;
           import javax.annotation.processing.Generated;
           import org.immutables.value.Value;
           """;
  }

}
