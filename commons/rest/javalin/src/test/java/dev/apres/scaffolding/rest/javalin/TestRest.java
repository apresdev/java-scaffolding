package dev.apres.scaffolding.rest.javalin;

import com.google.common.truth.Truth;
import okhttp3.Response;

import dev.apres.scaffolding.message.Messages;

public interface TestRest {

  default void assertResponse(Response response, int status, String json) throws Exception {
    if (response.code() == status) {
      Truth.assertThat(response.body().string()).isEqualTo(json);
    } else {
      String body = response.body().string();
      throw new AssertionError(Messages.format("response status is {}, not {}. Body: {}", response.code(), status, body));
    }
  }

}
