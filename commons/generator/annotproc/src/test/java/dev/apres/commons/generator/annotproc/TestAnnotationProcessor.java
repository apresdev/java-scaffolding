package dev.apres.scaffolding.generator.annotproc;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.processing.Processor;
import javax.tools.JavaFileObject;

import com.google.common.base.Joiner;
import com.google.common.truth.Truth;
import com.google.testing.compile.CompileTester;
import com.google.testing.compile.JavaFileObjects;
import com.google.testing.compile.JavaSourcesSubjectFactory;

import dev.apres.scaffolding.message.Messages;

public interface TestAnnotationProcessor {

  default CompileTester compile(JavaFileObject source, Iterable<? extends Processor> processors) {
    return compile(List.of(source), processors);
  }

  default CompileTester compile(Iterable<? extends JavaFileObject> sources, Iterable<? extends Processor> processors) {
    return Truth.assert_()
        .about(JavaSourcesSubjectFactory.javaSources())
        .that(sources)
        .processedWith(processors);
  }

  default JavaFileObject javaFile(String name, String source) {
    return JavaFileObjects.forSourceString(getClass().getPackageName() + ".test." + name, source);
  }

  default String imports(Collection<String> imports) {
    return Joiner.on("\n")
        .join(imports.stream()
                  .filter(s -> !s.isBlank())
                  .sorted()
                  .map(i -> Messages.format("import {};", i))
                  .collect(Collectors.toList()));
  }

}
