package dev.apres.scaffolding.rest;

import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.test.BaseTest;

class RestExceptionTest extends BaseTest {

  @Test
  void testErrorFromUserMessage() throws Exception {
    RestException ex = new RestException(UserMessage.of("code", "message"), new RuntimeException("cause"));
    Truth.assertThat(ex.status()).isEqualTo(RestStatus.INTERNAL_SERVER_ERROR);
    Truth.assertThat(ex.errors()).containsExactly(_RestError.builder().message("code").description("message").build());
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("message. Errors: [RestError{message=code, description=message}]");
  }

  @Test
  void testRestStatus() throws Exception {
    RestException ex = new RestException(RestStatus.UNAUTHORIZED, UserMessage.of("401", "not authorized"));
    Truth.assertThat(ex.status()).isEqualTo(RestStatus.UNAUTHORIZED);
    Truth.assertThat(ex.errors()).containsExactly(_RestError.builder().message("401").description("not authorized").build());
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("not authorized. Errors: [RestError{message=401, description=not authorized}]");
  }

  @Test
  void testRestError() throws Exception {
    RestError error = _RestError.builder().message("401").description("not authorized").build();
    RestException ex = new RestException(RestStatus.UNAUTHORIZED, SimpleMessage.of("not authorized"), error);
    Truth.assertThat(ex.status()).isEqualTo(RestStatus.UNAUTHORIZED);
    Truth.assertThat(ex.errors()).containsExactly(error);
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("not authorized. Errors: [RestError{message=401, description=not authorized}]");
  }

  @Test
  void testRestErrors() throws Exception {
    List<RestError> errors = List.of(
        _RestError.builder().message("401").description("not authorized").build(),
        _RestError.builder().message("403").description("forbidden").build()
    );
    RestException ex = new RestException(RestStatus.UNAUTHORIZED, SimpleMessage.of("not authorized"), errors);
    Truth.assertThat(ex.status()).isEqualTo(RestStatus.UNAUTHORIZED);
    Truth.assertThat(ex.errors()).containsExactlyElementsIn(errors);
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("not authorized. Errors: [RestError{message=401, description=not authorized}, "
                   + "RestError{message=403, description=forbidden}]");
  }

}
