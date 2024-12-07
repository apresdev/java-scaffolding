package dev.apres.scaffolding.generator.java;

import java.io.IOException;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.processing.Filer;

import com.google.re2j.Pattern;
import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.JavaFile;
import com.squareup.javapoet.TypeSpec;

import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;

// utility to help with code generation using javapoet
public final class JavaPoet {

  private static final Pattern REPEAT_UNDERSCORE = Pattern.compile("_+");
  private static final char UNDERSCORE = '_';
  private static final String DEFAULT_MEMBER = "value";

  public static final String UNCHECKED = "unchecked";

  private JavaPoet() {
    throw new AssertionError();
  }

  @Nonnull
  public static ClassName generatedClassFrom(@Nonnull final ClassName base, @Nonnull final String pattern) {
    return generatedClassFrom(base, name -> Messages.format(pattern, name));
  }

  @Nonnull
  public static ClassName generatedClassFrom(@Nonnull final ClassName base, @Nonnull final UnaryOperator<String> name) {
    String className = name.apply(base.simpleName());
    className = REPEAT_UNDERSCORE.matcher(className).replaceAll("_");
    return ClassName.get(base.packageName(), className);
  }

  @Nonnull
  public static String baseClassName(final String name) {
    String baseName = name;
    if (baseName.charAt(0) == UNDERSCORE) {
      baseName = baseName.substring(1);
    }
    final int lastUnderscore = baseName.lastIndexOf(UNDERSCORE);
    if (lastUnderscore > 0) {
      baseName = baseName.substring(0, lastUnderscore);
    }
    return baseName;
  }

  @Nonnull
  public static <T> CodeBlock arrayInitializer(@Nonnull final Stream<? extends T> elements) {
    return arrayInitializer(elements, value -> CodeBlock.of("$S", value));
  }

  @Nonnull
  public static <T> CodeBlock arrayInitializer(@Nonnull final Stream<? extends T> elements, @Nonnull final Function<T, CodeBlock> mapper) {
    return elements.map(mapper).collect(CodeBlock.joining(", ", "{ ", " }"));
  }

  @Nonnull
  public static AnnotationSpec annotation(@Nonnull final Class<?> annotation, @Nonnull final CodeBlock value) {
    return annotation(ClassName.get(annotation), value);
  }

  @Nonnull
  public static AnnotationSpec annotation(@Nonnull final ClassName annotation, @Nonnull final CodeBlock value) {
    return AnnotationSpec.builder(annotation)
        .addMember(DEFAULT_MEMBER, value)
        .build();
  }

  @Nonnull
  public static AnnotationSpec suppressUnchecked() {
    return suppressWarnings(UNCHECKED);
  }

  @Nonnull
  public static AnnotationSpec suppressWarnings(final String... warnings) {
    return annotation(SuppressWarnings.class, arrayInitializer(Arrays.stream(warnings)));
  }

  public static void writeGenerated(
      @Nonnull final Filer filer,
      @Nonnull final Consumer<? super Message> info,
      @Nonnull final Consumer<? super Message> error,
      @Nonnull final TypeSpec.Builder builder,
      @Nonnull final ClassName name,
      @Nonnull final Object processed
  ) {
    try {
      info.accept(SimpleMessage.of("Writing generated class {} for {}", name, processed));
      JavaFile.builder(name.packageName(), builder.build()).build().writeTo(filer);
    } catch (final IOException e) {
      error.accept(SimpleMessage.of(
          "Error writing generated class {} for {}:\n{}",
          name,
          processed,
          Messages.printStackTrace(e)
      ));
    }
  }

}
