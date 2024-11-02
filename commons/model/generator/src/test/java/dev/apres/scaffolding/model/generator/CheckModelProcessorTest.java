package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

class CheckModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testCheckNormalize() throws Exception {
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

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#normalize", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @Value.Check
          public _MyModel_Model normalize() {
            return (_MyModel_Model) MyModel.super.normalize();
          }
        }
        """, defaultPackageAndImports(), defaultGeneratedModelAnnotations());
    compileSimple("""
                  package dev.apres.scaffolding.model.generator.test;

                  import dev.apres.scaffolding.model.annotation.Model;
                  import javax.annotation.Nonnull;
                  import org.immutables.value.Value;

                  @Model
                  public interface MyModel {
                    @Nonnull
                    String str();

                    @Value.Check
                    default MyModel normalize() {
                      return this;
                    }

                  }
                  """, expected);
  }

  @Test
  void testCheckValidate() throws Exception {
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
                  import org.immutables.value.Value;

                  @Model
                  public interface MyModel {
                    @Nonnull
                    String str();

                    @Value.Check
                    default void validate() {
                      // ...
                    }

                  }
                  """, expected);
  }

}
