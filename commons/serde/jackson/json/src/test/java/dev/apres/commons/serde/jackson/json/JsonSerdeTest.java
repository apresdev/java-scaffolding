package dev.apres.scaffolding.serde.jackson.json;

import java.util.List;
import javax.inject.Singleton;

import dagger.Component;
import org.junit.jupiter.api.BeforeEach;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.JacksonSerdeTestModule;
import dev.apres.scaffolding.serde.jackson.TestJsonSerde;
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;
import dev.apres.scaffolding.test.BaseTest;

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
