package dev.apres.scaffolding.model.generator;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.message.Messages;

class ComputedModelProcessorTest extends BaseModelProcessorTest {

  private static final String IMM_DERIVED = "Derived";
  private static final String IMM_LAZY = "Lazy";
  private static final String IMM_DEFAULT = "Default";
  private static final String IMM_AUXILIARY = "@Value.Auxiliary";
  private static final String JSON_IGNORE = "@JsonIgnore";

  @ParameterizedTest
  @MethodSource("defaultValueTestCases")
  void testDefaultPropertyValue(String type, String annotation) throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @Value.{}
          public String str() {
            return MyModel.super.str();
          }
        }
        """, defaultPackageAndImports(!STANDARD.equals(type)), defaultGeneratedModelAnnotations(), annotation);
    compileSimple(Messages.format("""
                                  package dev.apres.scaffolding.model.generator.test;

                                  import dev.apres.scaffolding.model.annotation.Model;
                                  import javax.annotation.Nonnull;

                                  @Model
                                  public interface MyModel {
                                    @Model.Property(type = Model.PropertyType.{})
                                    @Nonnull
                                    default String str() {
                                      return "value";
                                    }
                                  }
                                  """, type), expected);
  }

  @ParameterizedTest
  @MethodSource("transientTestCases")
  void testTransientProperty(String type, String annotation, String auxiliary) throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @Value.{}
          {}
          public String str() {
            return MyModel.super.str();
          }
        }
        """, defaultPackageAndImports(true), defaultGeneratedModelAnnotations(), annotation, auxiliary);
    compileSimple(Messages.format("""
                                  package dev.apres.scaffolding.model.generator.test;

                                  import dev.apres.scaffolding.model.annotation.Model;
                                  import javax.annotation.Nonnull;

                                  @Model
                                  public interface MyModel {
                                    @Model.Property(type = Model.PropertyType.{})
                                    @Model.Transient
                                    @Nonnull
                                    default String str() {
                                      return "value";
                                    }
                                  }
                                  """, type), expected);
  }

  private static Stream<Arguments> defaultValueTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(COMPUTED, IMM_DERIVED + "\n  " + JSON_IGNORE))
        .add(Arguments.of(LAZY, IMM_LAZY + "\n  " + JSON_IGNORE))
        .add(Arguments.of(STANDARD, IMM_DEFAULT + "\n  @JsonProperty(\"str\")"))
        .build();
  }

  private static Stream<Arguments> transientTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(COMPUTED, IMM_DERIVED, IMM_AUXILIARY + "\n  " + JSON_IGNORE))
        .add(Arguments.of(LAZY, IMM_LAZY, JSON_IGNORE))
        .add(Arguments.of(STANDARD, IMM_DEFAULT, IMM_AUXILIARY + "\n  " + JSON_IGNORE))
        .build();
  }

}
