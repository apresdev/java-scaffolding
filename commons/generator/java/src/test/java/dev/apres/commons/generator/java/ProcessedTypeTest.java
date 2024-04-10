package dev.apres.scaffolding.generator.java;

import javax.lang.model.element.Name;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.SimpleElementVisitor8;

import com.google.common.truth.Truth;
import com.squareup.javapoet.ClassName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;

import dev.apres.scaffolding.test.BaseTest;

class ProcessedTypeTest extends BaseTest {

  @Mock
  private TypeElement type;
  @Mock
  private Name name;
  @Mock
  private PackageElement pkg;
  @Captor
  private ArgumentCaptor<SimpleElementVisitor8<ClassName, Void>> visitor;

  private ProcessedType<Test> processed;

  @BeforeEach
  void beforeEach() throws Exception {
    when(type.getSimpleName()).thenReturn(name);
    when(name.toString()).thenReturn("MyType");
    when(type.getEnclosingElement()).thenReturn(pkg);
    when(pkg.accept(visitor.capture(), eq(null))).thenReturn(ClassName.get(MyType.class));
    processed = new ProcessedType<>(type, Test.class);

    Truth.assertThat(visitor.getValue()).isNotNull();
  }

  @Test
  void testType() throws Exception {
    Truth.assertThat(processed.type()).isSameInstanceAs(type);
  }

  @Test
  void testName() throws Exception {
    Truth.assertThat(processed.name().toString()).isEqualTo("dev.apres.scaffolding.generator.java.ProcessedTypeTest.MyType");
  }

  @Test
  void testToString() throws Exception {
    when(type.toString()).thenReturn("my.pkg.MyType");
    Truth.assertThat(processed.toString()).isEqualTo("my.pkg.MyType");
  }

  private static class MyType {}

}
