package dev.apres.commons.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.commons.message.Messages;

class LazyHashModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testNoLazyHash() throws Exception {
    String expected = generatedSource(false, PUBLIC, SAME, EMPTY, SECRET);
    compileSimple(Messages.format("""
                                  package dev.apres.commons.model.generator.test;

                                  import dev.apres.commons.model.annotation.Model;
                                  import javax.annotation.Nonnull;

                                  @Model(lazyHash= false)
                                  public interface MyModel {
                                    @Nonnull
                                    String str();
                                  }
                                  """), expected);
  }

}
