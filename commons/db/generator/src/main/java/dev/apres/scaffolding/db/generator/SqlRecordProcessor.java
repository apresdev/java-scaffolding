package dev.apres.scaffolding.db.generator;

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

import dev.apres.scaffolding.db.sql.SqlRecord;
import dev.apres.scaffolding.db.sql.SqlRecordBuilder;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;

/**
 * Annotation processor providing a {@link SqlRecordBuilder} from a model object annotated with {@link SqlRecord}.
 */
@SupportedAnnotationTypes("dev.apres.scaffolding.db.sql.SqlRecord")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
@AutoService(Processor.class)
public class SqlRecordProcessor extends AbstractProcessor {

  @Override
  @SuppressWarnings("PMD.GuardLogStatement")
  public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
    ProcessorContext context = new ProcessorContext(processingEnv);
    RecordBuilderProcessor processor = new RecordBuilderProcessor(context);
    for (Element element : roundEnv.getElementsAnnotatedWith(SqlRecord.class)) {
      context.info(SimpleMessage.of("SqlRecordProcessor - Processing {}", element));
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
