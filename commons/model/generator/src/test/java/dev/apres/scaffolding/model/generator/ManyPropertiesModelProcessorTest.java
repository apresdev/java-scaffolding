package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import dev.apres.scaffolding.message.Messages;

class ManyPropertiesModelProcessorTest extends BaseModelProcessorTest {

  // beyond 700, getting a stack overflow in the compiler, sometimes sooner depending on where it runs
  // seems like a high-enough number of properties for a single class!
  // this test is just to make sure it doesn't get worse
  @ParameterizedTest
  @ValueSource(ints = { 10, 50, 100, 200, 500 })
  void testManyProperties(int n) {
    StringBuilder source = new StringBuilder(1024);
    source.append("""
                  package dev.apres.scaffolding.model.generator.test;

                  import dev.apres.scaffolding.model.annotation.Model;
                  import dev.apres.scaffolding.property.PropertyBasedObject;
                  import javax.annotation.Nonnull;

                  @Model
                  public interface MyModel extends PropertyBasedObject<MyModel> {
                  """);
    for (int i = 0; i < n; i++) {
      source.append(Messages.format("""
                                      @Nonnull
                                      String str{}();
                                    """, i));
    }
    source.append('}');
    compile(source(source.toString())).compilesWithoutError()
        .withNoteCount(2)
        .withNoteContaining("ModelProcessor - Processing dev.apres.scaffolding.model.generator.test.MyModel")
        .and()
        .withNoteContaining("""
                            Writing generated class dev.apres.scaffolding.model.generator.test._MyModel_Model \
                            for dev.apres.scaffolding.model.generator.test.MyModel""");
  }

}
