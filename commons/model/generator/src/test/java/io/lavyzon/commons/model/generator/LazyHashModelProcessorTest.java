package io.lavyzon.commons.model.generator;

import org.junit.jupiter.api.Test;

import io.lavyzon.commons.message.Messages;

class LazyHashModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testNoLazyHash() throws Exception {
    String expected = generatedSource(false, PUBLIC, SAME, EMPTY, SECRET);
    compileSimple(Messages.format("""
                                  package io.lavyzon.commons.model.generator.test;

                                  import io.lavyzon.commons.model.annotation.Model;
                                  import javax.annotation.Nonnull;

                                  @Model(lazyHash= false)
                                  public interface MyModel {
                                    @Nonnull
                                    String str();
                                  }
                                  """), expected);
  }

}
