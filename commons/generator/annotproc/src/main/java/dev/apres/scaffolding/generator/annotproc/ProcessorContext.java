package dev.apres.scaffolding.generator.annotproc;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.AnnotationValueVisitor;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic.Kind;
import javax.tools.FileObject;
import javax.tools.StandardLocation;

import com.squareup.javapoet.ClassName;

import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.registry.ConcurrentRegistry;
import dev.apres.scaffolding.registry.Registry;
import dev.apres.scaffolding.util.Check;

// a wrapper around the annotation processor context provided by the compiler
@SuppressWarnings({ "PMD.GuardLogStatement", "PMD.ExcessiveImports" })
public class ProcessorContext {

  private static final String FILE_SCHEME = "file";
  private static final Registry<String, Object> SINGLETONS = new ConcurrentRegistry<>("Annotation processor singletons");

  private final ProcessingEnvironment processingEnvironment;
  private final LazyReference<Path> projectPath;

  public ProcessorContext(ProcessingEnvironment processingEnvironment) {
    super();
    this.processingEnvironment = processingEnvironment;
    this.projectPath = LazyReference.reference(() -> projectPath(processingEnvironment));
  }

  @SuppressWarnings("unchecked")
  public <T> T singleton(String name, Supplier<T> supplier) {
    return (T) SINGLETONS.getOrCreate(name, supplier);
  }

  @Nonnull
  public Messager messager() {
    return processingEnvironment.getMessager();
  }

  @Nonnull
  public Filer filer() {
    return processingEnvironment.getFiler();
  }

  @Nonnull
  public Types types() {
    return processingEnvironment.getTypeUtils();
  }

  @Nonnull
  public Elements elements() {
    return processingEnvironment.getElementUtils();
  }

  @Nonnull
  public TypeMirror getType(Class<?> type) {
    return getType(type.getName());
  }

  @Nullable
  public TypeElement getTypeElement(String name) {
    return elements().getTypeElement(name);
  }

  @Nonnull
  public TypeMirror getType(String name) {
    return types().erasure(getTypeElement(name).asType());
  }

  public boolean isIterableType(TypeMirror type) {
    return types().isAssignable(type, getType(Iterable.class));
  }

  public boolean isMap(TypeMirror type) {
    return types().isAssignable(type, getType(Map.class));
  }

  public Optional<AnnotationMirror> findAnnotation(TypeElement type, Class<? extends Annotation> annotationType) {
    String name = annotationType.getCanonicalName();
    for (AnnotationMirror annotationMirror : type.getAnnotationMirrors()) {
      if (name.equals(annotationMirror.getAnnotationType().toString())) {
        return Optional.of(annotationMirror);
      }
    }
    return Optional.empty();
  }

  public <T> Optional<T> annotationValue(AnnotationMirror annotation, String member, AnnotationValueVisitor<? extends T, ?> visitor) {
    for (Entry<? extends ExecutableElement, ? extends AnnotationValue> entry : annotation.getElementValues().entrySet()) {
      if (member.equals(entry.getKey().getSimpleName().toString())) {
        return Optional.of(visitor.visit(entry.getValue()));
      }
    }
    return Optional.empty();
  }

  public void info(@Nonnull Message message) {
    log(Kind.NOTE, message.message());
  }

  public void warn(@Nonnull Message message) {
    log(Kind.WARNING, message.message());
  }

  public void error(@Nonnull Message message) {
    error(message.message());
  }

  public void error(@Nonnull String message) {
    log(Kind.ERROR, message);
  }

  public FileObject createResource(String pkg, String name, Element element) {
    try {
      return filer().createResource(StandardLocation.SOURCE_OUTPUT, pkg, name, element);
    } catch (IOException e) {
      throw new ProcessorException(SimpleMessage.of("Error creating resource {}/{}", pkg, name), e);
    }
  }

  public String copyToResource(TypeElement element, String relativeSource) {
    Check.that(!Paths.get(relativeSource).isAbsolute())
        .otherwise(() -> SimpleMessage.of("Source path to copy to a resource must be relative: {}", relativeSource));
    return copyToResource(element, projectPath().resolve(relativeSource));
  }

  public String copyToResource(TypeElement element, Path source) {
    String pkg = ClassName.get(element).packageName();
    String name = source.getFileName().toString();
    FileObject resource = createResource(pkg, name, element);
    info(SimpleMessage.of("Copying {} to {}", source, resource.toUri()));
    try (OutputStream stream = resource.openOutputStream()) {
      Files.copy(source, stream);
    } catch (IOException e) {
      throw new ProcessorException(SimpleMessage.of("Error copying {} to resource {}", source, resource.toUri()), e);
    }
    return Messages.format("{}/{}", pkg.replace('.', '/'), name);
  }

  public Path projectPath() {
    return projectPath.get();
  }

  private void log(Kind level, String message) {
    messager().printMessage(level, message);
  }

  private static Path projectPath(ProcessingEnvironment processingEnvironment) {
    try {
      // the resource won't actually be created if not written to
      FileObject resource = processingEnvironment.getFiler()
          .createResource(
              StandardLocation.SOURCE_OUTPUT,
              "",
              Files.createTempFile("", "").getFileName().toString(),
              processingEnvironment.getElementUtils().getTypeElement(Object.class.getName())
          );
      URI uri = resource.toUri();
      if (!FILE_SCHEME.equals(uri.getScheme())) {
        // probably running a test with a memory filer, use the current path as the project path
        return Paths.get("").toAbsolutePath();
      }
      // assuming a maven layout, sources are generated under target/generated-sources/annotations
      return Paths.get(uri)
          .getParent() // annotations
          .getParent() // generated-sources
          .getParent() // target
          .getParent(); // project path
    } catch (IOException e) {
      throw new ProcessorException("Error looking up project path for annotation processor " + e.getMessage(), e);
    }
  }

}
