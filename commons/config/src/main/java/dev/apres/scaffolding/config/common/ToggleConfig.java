package dev.apres.scaffolding.config.common;

import java.io.IOException;
import javax.annotation.Nonnull;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.google.common.base.Ascii;

import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.config.ConfigurationException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface ToggleConfig extends Config {

  enum State {
    ON(true), OFF(false);

    private final boolean enabled;

    State(boolean enabled) {
      this.enabled = enabled;
    }

    public boolean enabled() {
      return enabled;
    }
  }

  @Nonnull
  @JsonDeserialize(using = StateDeserializer.class)
  State state();

  class StateDeserializer extends JsonDeserializer<State> {

    @Override
    @SuppressWarnings("PMD.CyclomaticComplexity")
    public State deserialize(JsonParser parser, DeserializationContext context) throws IOException {
      String state = parser.readValueAs(String.class);
      return switch (Ascii.toLowerCase(state)) {
        case "on", "enable", "enabled", "true" -> State.ON;
        case "off", "disable", "disabled", "false" -> State.OFF;
        default -> throw new ConfigurationException(SimpleMessage.of("Invalid toggle state: '{}'", state));
      };
    }

  }

}
