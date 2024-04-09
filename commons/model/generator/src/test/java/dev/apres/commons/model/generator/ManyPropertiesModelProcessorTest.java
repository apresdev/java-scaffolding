package io.lavyzon.commons.model.generator;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import io.lavyzon.commons.message.Messages;

class ManyPropertiesModelProcessorTest extends BaseModelProcessorTest {

  // beyond 700, getting a stack overflow in the compiler, sometimes sooner depending on where it runs
  // seems like a high-enough number of properties for a single class!
  // this test is just to make sure it doesn't get worse
  @ParameterizedTest
  @ValueSource(ints = { 10, 50, 100, 200, 500 })
  void testManyProperties(int n) {
    StringBuilder source = new StringBuilder(1024);
    source.append("""
                  package io.lavyzon.commons.model.generator.test;

                  import io.lavyzon.commons.model.annotation.Model;
                  import io.lavyzon.commons.property.PropertyBasedObject;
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
        .withNoteCount(1)
        .withNoteContaining("""
                            Writing generated class io.lavyzon.commons.model.generator.test._MyModel_Model \
                            for io.lavyzon.commons.model.generator.test.MyModel""");
  }

}
