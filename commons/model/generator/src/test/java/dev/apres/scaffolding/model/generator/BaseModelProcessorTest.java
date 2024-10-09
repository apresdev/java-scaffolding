package dev.apres.scaffolding.model.generator;

import java.util.List;
import javax.tools.JavaFileObject;

import com.google.testing.compile.CompileTester;

import dev.apres.scaffolding.generator.annotproc.TestAnnotationProcessor;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.test.BaseTest;

class BaseModelProcessorTest extends BaseTest implements TestAnnotationProcessor {

  static final String NO_PROC_FOR_ANNOT = "No processor claimed any of these annotations";
  static final String DEFAULT_MODEL = "@Model";
  static final String EMPTY = "";
  static final String PUBLIC = "public ";
  static final String PACKAGE = "PACKAGE";
  static final String SAME = "SAME";
  static final String SECRET = "***";
  static final String STANDARD = "STANDARD";
  static final String COMPUTED = "COMPUTED";
  static final String LAZY = "LAZY";
  static final String TO_STRING = "ToString";
  static final String EQUALS = "Equals";
  static final String HASH_CODE = "HashCode";
  static final String IGNORE = "Ignore";
  static final List<String> MODEL_ANNOTATIONS = List.of(
      "Property",
      "Secret",
      "Transient",
      IGNORE
  );
  static final List<String> OBJECT_ANNOTATION = List.of(TO_STRING, EQUALS, HASH_CODE);

  void compileSimple(String source, String expected) throws Exception {
    compile(source(source))
        .compilesWithoutError()
        .withWarningCount(2)
        .withWarningContaining(NO_PROC_FOR_ANNOT)
        .and()
        .withNoteCount(2)
        .withNoteContaining("ModelProcessor - Processing dev.apres.scaffolding.model.generator.test.MyModel")
        .and()
        .withNoteContaining("Writing generated class dev.apres.scaffolding.model.generator.test._MyModel_Model "
                            + "for dev.apres.scaffolding.model.generator.test.MyModel")
        .and()
        .and()
        .generatesSources(expected(expected));
  }

  CompileTester compile(String source) {
    return compile(source(source));
  }

  CompileTester compile(JavaFileObject... sources) {
    return compile(List.of(sources));
  }

  CompileTester compile(Iterable<? extends JavaFileObject> sources) {
    return compile(sources, List.of(new ModelProcessor()));
  }

  JavaFileObject source(String source) {
    return javaFile("MyModel", source);
  }

  JavaFileObject expected(String source) {
    return javaFile("MyModel_Model", source);
  }

  String generatedSource(boolean lazyHash, String generatedVisibility, String immutableVisibility, String plural, String secretMask) {
    return Messages.format(
        """
        {}

        {}
        {}abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();
        }
        """, defaultPackageAndImports(), modelAnnotations(lazyHash, immutableVisibility, plural, secretMask, true), generatedVisibility);
  }

  String defaultPackageAndImports() {
    return defaultPackageAndImports(false);
  }

  String defaultPackageAndImports(boolean jsonIgnore) {
    return Messages.format("""
                           package dev.apres.scaffolding.model.generator.test;

                           import com.fasterxml.jackson.annotation.Json{};
                           import com.fasterxml.jackson.databind.annotation.JsonSerialize;
                           import java.lang.Override;
                           import java.lang.String;
                           import javax.annotation.Nonnull;
                           import javax.annotation.Nullable;
                           import javax.annotation.processing.Generated;
                           import org.immutables.value.Value;
                           """, jsonIgnore ? "Ignore" : "Property");
  }

  String packageAndImportsWithList() {
    return """
           package dev.apres.scaffolding.model.generator.test;

           import com.fasterxml.jackson.annotation.JsonAlias;
           import com.fasterxml.jackson.annotation.JsonProperty;
           import com.fasterxml.jackson.databind.annotation.JsonSerialize;
           import java.lang.Override;
           import java.lang.String;
           import java.util.List;
           import javax.annotation.Nonnull;
           import javax.annotation.Nullable;
           import javax.annotation.processing.Generated;
           import org.immutables.value.Value;
           """;
  }

  String defaultGeneratedModelAnnotations() {
    return modelAnnotations(true, SAME, EMPTY, SECRET, true);
  }

  String modelAnnotations(boolean lazy, String visibility, String pluralDictionary, String secretMask, boolean json) {
    return Messages.format(
        """
        @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel", "dev.apres.scaffolding.model.generator.ModelProcessor" })
        {}
        {}{}
        """, immutableAnnotation(lazy), styleAnnotation(visibility, pluralDictionary, secretMask), json ? "\n@JsonSerialize" : EMPTY);
  }

  String immutableAnnotation(boolean lazy) {
    return Messages.format(
        """
        @Value.Immutable(
            lazyhash = {}
        )\
        """, lazy);
  }

  String styleAnnotation(String visibility, String pluralDictionary, String secretMask) {
    return Messages.format(
        """
        @Value.Style(
            get = \\{},
            set = "with*",
            typeAbstract = "_*_Model",
            typeImmutable = "_*",
            passAnnotations = { Nullable.class, Nonnull.class },
            visibility = Value.Style.ImplementationVisibility.{},
            builderVisibility = Value.Style.BuilderVisibility.{},
            depluralize = true,
            depluralizeDictionary = { {} },
            redactedMask = "{}"
        )\
        """, visibility, visibility, pluralDictionary, secretMask);
  }

}
