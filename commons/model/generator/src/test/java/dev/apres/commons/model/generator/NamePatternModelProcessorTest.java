package dev.apres.scaffolding.model.generator;

import java.util.List;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

class NamePatternModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testNameWithUnderscore() throws Exception {
    String source = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;
        import javax.annotation.Nonnull;

        @Model(modelNamePattern = "_MyModel_Model")
        public interface _MyModel_Suffix {
          @Nonnull
          String str();
        }
        """);
    compile(List.of(javaFile("_MyModel_Suffix", source)))
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile("_MyModel_Model", Messages.format(
            """
            {}

            @Generated({ "dev.apres.scaffolding.model.generator.test._MyModel_Suffix", "dev.apres.scaffolding.model.generator.ModelProcessor" })
            @Value.Immutable(
                lazyhash = true
            )
            @Value.Style(
                get = {},
                set = "with*",
                typeAbstract = "_*_Model",
                typeImmutable = "_*",
                passAnnotations = { Nullable.class, Nonnull.class },
                visibility = Value.Style.ImplementationVisibility.SAME,
                builderVisibility = Value.Style.BuilderVisibility.SAME,
                depluralize = true,
                depluralizeDictionary = {  },
                redactedMask = "***"
            )
            @JsonSerialize
            public abstract class _MyModel_Model implements _MyModel_Suffix {
              @Override
              @Generated({ "dev.apres.scaffolding.model.generator.test._MyModel_Suffix#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
              @Nonnull
              @JsonProperty("str")
              public abstract String str();
            }
            """, defaultPackageAndImports())));
  }

}
