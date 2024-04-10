package dev.apres.scaffolding.generator.annotproc;

import java.util.Optional;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementVisitor;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.TypeParameterElement;
import javax.lang.model.element.VariableElement;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

// base element visitor that either ignores visited element by default, or fails if subclasses don't handle the element
public abstract class BaseElementVisitor<R, C> implements ElementVisitor<Optional<R>, C> {

  private final boolean lenient;

  public BaseElementVisitor(boolean lenient) {
    super();
    this.lenient = lenient;
  }

  @Override
  public Optional<R> visit(Element e, C context) {
    check(e);
    return Optional.empty();
  }

  @Override
  public Optional<R> visitPackage(PackageElement e, C context) {
    check(e);
    return Optional.empty();
  }

  @Override
  public Optional<R> visitType(TypeElement e, C context) {
    check(e);
    return Optional.empty();
  }

  @Override
  public Optional<R> visitVariable(VariableElement e, C context) {
    check(e);
    return Optional.empty();
  }

  @Override
  public Optional<R> visitExecutable(ExecutableElement e, C context) {
    check(e);
    return Optional.empty();
  }

  @Override
  public Optional<R> visitTypeParameter(TypeParameterElement e, C context) {
    check(e);
    return Optional.empty();
  }

  @Override
  public Optional<R> visitUnknown(Element e, C context) {
    check(e);
    return Optional.empty();
  }

  private void check(Element element) {
    Check.that(lenient)
        .otherwise(() -> SimpleMessage.of("Visiting an unsupported element: {}", element));
  }

}
