package dev.apres.scaffolding.message;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.immutable.TestImmutable;
import dev.apres.scaffolding.test.BaseTest;

class UserMessageTest extends BaseTest implements TestImmutable<UserMessage> {

  @Override
  public InstanceWrapper<UserMessage> instances() {
    return new InstanceWrapper<>(
        () -> UserMessage.of("error1", SimpleMessage.of("bad parameter value: {}", "bad"), "bad param '{}'", "bad"),
        UserMessage.of("error2", SimpleMessage.of("not authorized, {} is not an admin", "user1"), "Not Authorized")
    );
  }

  @Test
  void testNoDetails() throws Exception {
    UserMessage message = UserMessage.of("no_details", "msg {}", "param");
    Truth.assertThat(message.details().message()).isEqualTo("msg param");
  }

  @Test
  void testFromMessage() throws Exception {
    UserMessage message = UserMessage.of("code", SimpleMessage.of("details"), SimpleMessage.of("reason"));
    Truth.assertThat(message.details().message()).isEqualTo("details");
    Truth.assertThat(message.message()).isEqualTo("reason");
  }

}
