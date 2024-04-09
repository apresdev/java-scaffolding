package dev.apres.scaffolding.serde.jackson;

import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Set;
import javax.inject.Singleton;

import com.google.common.truth.Truth;
import dagger.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.serde.jackson.JacksonModule.BlackbirdJacksonModule;
import dev.apres.scaffolding.serde.jackson.JacksonModule.GuavaJacksonModule;
import dev.apres.scaffolding.serde.jackson.JacksonModule.JavaTimeJacksonModule;
import dev.apres.scaffolding.serde.jackson.JacksonModule.Jdk8JacksonModule;
import dev.apres.scaffolding.serde.jackson.JacksonSerdeTest.TestJacksonSerde;
import dev.apres.scaffolding.serde.jackson.config.ConfiguratorModule.EnumConfiguratorModule;
import dev.apres.scaffolding.serde.jackson.config.ConfiguratorModule.ModuleConfiguratorModule;
import dev.apres.scaffolding.serde.jackson.config.ConfiguratorModule.NonEmptyConfiguratorModule;
import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonDeserializer;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonDeserializerModule;
import dev.apres.scaffolding.test.BaseTest;

class JacksonSerdeWithoutDateModuleTest extends BaseTest implements TestDates {

  private Serde serde;

  @BeforeEach
  void beforeEach() throws Exception {
    JacksonWithoutDateModuleComponent component = DaggerJacksonSerdeWithoutDateModuleTest_JacksonWithoutDateModuleComponent.create();
    serde = new TestJacksonSerde(component.configurators(), component.deserializers());
  }

  @Test
  void testSerializeDateWithDateFormatter() throws Exception {
    // custom date time module not wired, so default Jackson behaviour, and date time formatter ignored
    Truth.assertThat(serde.serialize(MOCK_ZDT, SerializationContext.of().withDateTimeFormatter(DateTimeFormatter.RFC_1123_DATE_TIME)).asString())
        .isEqualTo("1234567890.123000000");
  }

  @Singleton
  @Component(
      modules = {
          JacksonModule.class,
          JacksonDeserializerModule.class,
          BlackbirdJacksonModule.class,
          Jdk8JacksonModule.class,
          GuavaJacksonModule.class,
          JavaTimeJacksonModule.class,
          EnumConfiguratorModule.class,
          ModuleConfiguratorModule.class,
          NonEmptyConfiguratorModule.class
      }
  )
  interface JacksonWithoutDateModuleComponent {

    Set<JacksonConfigurator> configurators();

    Map<Class<?>, JacksonDeserializer<?>> deserializers();

  }

}
