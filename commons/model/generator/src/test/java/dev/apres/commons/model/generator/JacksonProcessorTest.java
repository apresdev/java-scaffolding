package io.lavyzon.commons.model.generator;

import javax.lang.model.element.TypeElement;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import io.lavyzon.commons.generator.annotproc.ProcessorContext;
import io.lavyzon.commons.generator.java.ProcessedType;
import io.lavyzon.commons.message.SimpleMessage;
import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.test.BaseTest;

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
