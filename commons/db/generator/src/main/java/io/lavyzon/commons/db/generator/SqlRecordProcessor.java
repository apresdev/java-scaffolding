package io.lavyzon.commons.db.generator;

import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;

import com.google.auto.service.AutoService;

import io.lavyzon.commons.db.sql.SqlRecord;
import io.lavyzon.commons.db.sql.SqlRecordBuilder;
import io.lavyzon.commons.generator.annotproc.ProcessorContext;
import io.lavyzon.commons.generator.java.ProcessedType;
import io.lavyzon.commons.message.SimpleMessage;
import io.lavyzon.commons.model.annotation.Model;

/**
 * Annotation processor providing a {@link SqlRecordBuilder} from a model object annotated with {@link SqlRecord}.
 */
@SupportedAnnotationTypes("io.lavyzon.commons.db.sql.SqlRecord")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
@AutoService(Processor.class)
public class SqlRecordProcessor extends AbstractProcessor {

  @Override
  @SuppressWarnings("PMD.GuardLogStatement")
  public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
    ProcessorContext context = new ProcessorContext(processingEnv);
    RecordBuilderProcessor processor = new RecordBuilderProcessor(context);
    for (Element element : roundEnv.getElementsAnnotatedWith(SqlRecord.class)) {
      TypeElement type = (TypeElement) element;
      // @SqlRecord can only be applied to @Model objects
      if (type.getAnnotation(Model.class) == null) {
        context.error(SimpleMessage.of("a SqlRecord must be declared within an interface annotated with @Model: {}", type));
        continue;
      }
      ProcessedType<SqlRecord> processedType = new ProcessedType<>(type, SqlRecord.class);
      processor.process(processedType);
    }
    return true;
  }

}
