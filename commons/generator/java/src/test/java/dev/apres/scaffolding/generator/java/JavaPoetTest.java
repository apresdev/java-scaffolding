package dev.apres.scaffolding.generator.java;

import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.nio.file.spi.FileSystemProvider;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Generated;
import javax.lang.model.element.Element;
import javax.tools.JavaFileObject;

import com.google.common.truth.Truth;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.TypeSpec;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class JavaPoetTest extends BaseTest implements TestUtilities {

  @Mock
  FileSystemProvider fileSystemProvider;
  @Mock
  FileSystem fileSystem;
  @Mock
  Path path;
  @Mock
  File file;
  @Mock
  private Filer filer;
  @Mock
  private JavaFileObject javaFile;

  @Test
  void testGeneratedClassFrom() throws Exception {
    Truth.assertThat(JavaPoet.generatedClassFrom(ClassName.get(JavaPoetTest.class), "_{}").canonicalName())
        .isEqualTo("dev.apres.scaffolding.generator.java._JavaPoetTest");
  }

  @Test
  void testGeneratedClassFromOtherGeneratedClass() throws Exception {
    Truth.assertThat(JavaPoet.generatedClassFrom(ClassName.get(_GeneratedType.class), "_{}_Gen").canonicalName())
        .isEqualTo("dev.apres.scaffolding.generator.java._GeneratedType_Gen");
  }

  @Test
  void testBaseClassName() throws Exception {
    Truth.assertThat(JavaPoet.baseClassName("JavaPoetTest")).isEqualTo("JavaPoetTest");
  }

  @Test
  void testBaseGeneratedClassName() throws Exception {
    Truth.assertThat(JavaPoet.baseClassName("_JavaPoetTest")).isEqualTo("JavaPoetTest");
  }

  @Test
  void testBaseGeneratedClassNameWithSuffix() throws Exception {
    Truth.assertThat(JavaPoet.baseClassName("_JavaPoetTest_Gen")).isEqualTo("JavaPoetTest");
  }

  @Test
  void testBaseGeneratedClassNameWithMultipleSuffixes() throws Exception {
    Truth.assertThat(JavaPoet.baseClassName("_JavaPoetTest_Suffix_Gen")).isEqualTo("JavaPoetTest_Suffix");
  }

  @Test
  void testArrayInitializer() throws Exception {
    Truth.assertThat(JavaPoet.arrayInitializer(List.of("a", "b", "c").stream()).toString())
        .isEqualTo("""
                   { "a", "b", "c" }""");
  }

  @Test
  void testAnnotation() throws Exception {
    Truth.assertThat(JavaPoet.annotation(Generated.class, CodeBlock.of("$S", "test")).toString())
        .isEqualTo("""
                   @javax.annotation.processing.Generated("test")""");
  }

  @Test
  void testSuppressUnchecked() throws Exception {
    Truth.assertThat(JavaPoet.suppressUnchecked().toString())
        .isEqualTo("""
                   @java.lang.SuppressWarnings({ "unchecked" })""");
  }

  @Test
  void testWrite() throws Exception {
    final Writer writer = new StringWriter();
    when(filer.createSourceFile(anyString(), any(Element[].class))).thenReturn(javaFile);
    when(javaFile.openWriter()).thenReturn(writer);
    final AtomicReference<Message> info = new AtomicReference<>();
    final AtomicReference<Message> error = new AtomicReference<>();
    JavaPoet.writeGenerated(
        filer,
        info::set,
        error::set,
        TypeSpec.classBuilder("MyGeneratedType"),
        ClassName.bestGuess("MyGeneratedType"),
        "pkg.MyType"
    );
    Truth.assertThat(info.get().message()).isEqualTo("Writing generated class MyGeneratedType for pkg.MyType");
    Truth.assertThat(error.get()).isNull();
    Truth.assertThat(writer.toString()).isEqualTo("""
                                                  class MyGeneratedType {
                                                  }
                                                  """);
  }

  @Test
  void testWriteFailure() throws Exception {
    doThrow(new IOException("error")).when(filer).createSourceFile(anyString(), any(Element[].class));
    final AtomicReference<Message> info = new AtomicReference<>();
    final AtomicReference<Message> error = new AtomicReference<>();
    JavaPoet.writeGenerated(
        filer,
        info::set,
        error::set,
        TypeSpec.classBuilder("MyGeneratedType"),
        ClassName.bestGuess("MyGeneratedType"),
        "pkg.MyType"
    );

    Truth.assertThat(info.get().message()).isEqualTo("Writing generated class MyGeneratedType for pkg.MyType");
    Truth.assertThat(error.get().message()).startsWith("""
                                                       Error writing generated class MyGeneratedType for pkg.MyType:
                                                       java.io.IOException: error
                                                         at com.squareup.javapoet.JavaFile.writeTo""");
  }

  // CHECKSTYLE.OFF: TypeName
  @SuppressWarnings("PMD.ClassNamingConventions")
  private interface _GeneratedType {}
  // CHECKSTYLE.ON: TypeName

}
