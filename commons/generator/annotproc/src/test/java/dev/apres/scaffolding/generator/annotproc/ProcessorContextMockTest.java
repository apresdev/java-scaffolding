package dev.apres.scaffolding.generator.annotproc;

import java.nio.file.Paths;
import javax.annotation.processing.Filer;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Elements;
import javax.tools.FileObject;
import javax.tools.StandardLocation;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.test.BaseTest;

class ProcessorContextMockTest extends BaseTest {

  @Mock
  private ProcessingEnvironment processingEnvironment;
  @Mock
  private Filer filer;
  @Mock
  private Elements elements;
  @Mock
  private TypeElement typeElement;
  @Mock
  private FileObject resource;

  private ProcessorContext context;

  @BeforeEach
  void beforeEach() throws Exception {
    context = new ProcessorContext(processingEnvironment);
  }

  @Test
  void testProjectPath() throws Exception {
    when(processingEnvironment.getFiler()).thenReturn(filer);
    when(processingEnvironment.getElementUtils()).thenReturn(elements);
    when(elements.getTypeElement(anyString())).thenReturn(typeElement);
    when(filer.createResource(eq(StandardLocation.SOURCE_OUTPUT), eq(""), anyString(), same(typeElement))).thenReturn(resource);
    when(resource.toUri()).thenReturn(Paths.get("target/generated-sources/annotations/ignore").toUri());
    Truth.assertThat(context.projectPath()).isEqualTo(Paths.get("").toAbsolutePath());
  }

  @Test
  void testSingleton() throws Exception {
    Truth.assertThat(context.singleton("test1", () -> "value1")).isEqualTo("value1");
    Truth.assertThat(context.singleton("test2", () -> "value2")).isEqualTo("value2");
    Truth.assertThat(context.singleton("test1", () -> "value3")).isEqualTo("value1");
  }

}
