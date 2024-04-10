package dev.apres.scaffolding.model.generator;

import javax.lang.model.element.TypeElement;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.test.BaseTest;

class JacksonProcessorTest extends BaseTest {

  @Mock
  private GeneratedModel model;
  @Mock
  private ProcessorContext context;
  @Mock
  private ProcessedType<Model> processed;
  @Mock
  private Model annotation;
  @Mock
  private TypeElement element;

  @BeforeEach
  void beforeEach() throws Exception {
    when(model.processed()).thenReturn(processed);
    when(processed.annotation()).thenReturn(annotation);
    when(annotation.jacksonIntegration()).thenReturn(true);
    when(model.context()).thenReturn(context);
  }

  @Test
  void testJsonPropertyNotInClassPath() throws Exception {
    when(context.getTypeElement(JsonProperty.class.getName())).thenReturn(null);
    invoke(JacksonProcessor.INSTANCE, "apply", new Class<?>[] { GeneratedModel.class }, new Object[] { model });

    verify(context, times(1)).warn(any(SimpleMessage.class));
  }

  @Test
  void testJsonSerializeNotInClassPath() throws Exception {
    when(context.getTypeElement(JsonSerialize.class.getName())).thenReturn(null);
    invoke(JacksonProcessor.INSTANCE, "apply", new Class<?>[] { GeneratedModel.class }, new Object[] { model });

    verify(context, times(1)).warn(any(SimpleMessage.class));
  }

  @Test
  void testAnnotationsInClassPath() throws Exception {
    when(context.getTypeElement(JsonProperty.class.getName())).thenReturn(element);
    when(context.getTypeElement(JsonSerialize.class.getName())).thenReturn(element);
    invoke(JacksonProcessor.INSTANCE, "apply", new Class<?>[] { GeneratedModel.class }, new Object[] { model });

    verify(context, never()).warn(any(SimpleMessage.class));
  }

}
