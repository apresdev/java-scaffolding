package dev.apres.scaffolding.app.cli;

import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class PicocliCommandFactoryTest extends BaseTest {

  private PicocliCommandFactory factory;
  private TestCommand1 command1;
  private TestCommand2 command2;

  @BeforeEach
  void beforeEach() throws Exception {
    command1 = new TestCommand1();
    command2 = new TestCommand2();
    factory = new PicocliCommandFactory(Map.of(
        TestCommand1.class, command1,
        TestCommand2.class, command2
    ));
  }

  @Test
  void testCreateCommand1() throws Exception {
    Truth.assertThat(factory.create(TestCommand1.class)).isSameInstanceAs(command1);
  }

  @Test
  void testCreateCommand2() throws Exception {
    Truth.assertThat(factory.create(TestCommand2.class)).isSameInstanceAs(command2);
  }

  @Test
  void testCreateCommand3() throws Exception {
    Truth.assertThat(factory.create(TestCommand3.class)).isInstanceOf(TestCommand3.class);
  }

  private static class TestCommand1 implements CliCommand {}

  private static class TestCommand2 implements CliCommand {}

  private static class TestCommand3 implements CliCommand {}

}
