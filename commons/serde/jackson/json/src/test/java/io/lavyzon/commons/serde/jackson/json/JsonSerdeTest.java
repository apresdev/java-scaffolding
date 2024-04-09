package io.lavyzon.commons.serde.jackson.json;

import java.util.List;
import javax.inject.Singleton;

import dagger.Component;
import org.junit.jupiter.api.BeforeEach;

import io.lavyzon.commons.date.DatesModule;
import io.lavyzon.commons.serde.Serde;
import io.lavyzon.commons.serde.jackson.DefaultJacksonModule;
import io.lavyzon.commons.serde.jackson.JacksonSerdeTestModule;
import io.lavyzon.commons.serde.jackson.TestJsonSerde;
import io.lavyzon.commons.serde.jackson.json.JsonModule.Json;
import io.lavyzon.commons.test.BaseTest;

class JsonSerdeTest extends BaseTest implements TestJsonSerde {

  private Serde json;

  @BeforeEach
  void beforeEach() throws Exception {
    json = DaggerJsonSerdeTest_JsonComponent.create().jsonSerde();
  }

  @Override
  public Serde serde() {
    return json;
  }

  @Override
  public Iterable<String> supportedStrings() {
    // these are not valid JSON, we're just doing best effort and checking if it starts with {, [, or "
    return List.of("{ something }", "[ something ]", "\" something \"");
  }

  @Override
  public String unsupportedString() {
    return "not JSON";
  }

  @Singleton
  @Component(
      modules = {
          DefaultJacksonModule.class,
          JacksonSerdeTestModule.class,
          JsonModule.class,
          DatesModule.class
      }
  )
  interface JsonComponent {

    @Json
    Serde jsonSerde();

  }

}
