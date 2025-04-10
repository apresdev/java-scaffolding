package dev.apres.scaffolding.rest;

import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;

import com.google.common.base.Ascii;
import com.google.common.net.HttpHeaders;
import org.slf4j.event.Level;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;
import dev.apres.scaffolding.rest.auth.AuthConfig;
import dev.apres.scaffolding.rest.auth._AuthConfig;
import dev.apres.scaffolding.unit.ByteUnit;
import dev.apres.scaffolding.unit.UnitQuantity;
import dev.apres.scaffolding.util.Loop;

@Model
public interface RestConfig extends Config {

  default int port() {
    return 8080;
  }

  @Nonnull
  default UnitQuantity<ByteUnit> maxRequestLength() {
    return new UnitQuantity<>(1, ByteUnit.MEGA);
  }

  @Nonnull
  default RestLogConfig log() {
    return _RestLogConfig.builder().build();
  }

  @Nonnull
  default AuthConfig auth() {
    return _AuthConfig.builder().build();
  }

  @Nonnull
  default RestCorsConfig cors() {
    return _RestCorsConfig.builder().build();
  }

  @Model
  interface RestCorsConfig extends Config {

    @Nonnull
    @Property(description = "The list of allowed hosts, may including wildcards (*)")
    List<String> hosts();

  }

  @Model
  interface RestLogConfig extends Config {

    default int maxBodyLength() {
      return 1024;
    }

    @Nonnull
    default Level success() {
      return Level.DEBUG;
    }

    @Nonnull
    default Level failure() {
      return Level.WARN;
    }

    @Nonnull
    default Level admin() {
      return Level.TRACE;
    }

    @Nonnull
    default RestObfuscationConfig obfuscation() {
      return _RestObfuscationConfig.builder().build();
    }

  }

  @Model
  interface RestObfuscationConfig extends Config {

    @Nonnull
    default String mask() {
      return Defaults.DEFAULT_REDACTED;
    }

    @Nonnull
    default Set<String> parameters() {
      return Set.of("password", "client_secret");
    }

    @Nonnull
    default Set<String> headers() {
      return Set.of(HttpHeaders.AUTHORIZATION, HttpHeaders.COOKIE);
    }

    @Nonnull
    @Property(type = PropertyType.COMPUTED)
    default Iterable<String> caseInsensitiveParameters() {
      return caseInsensitive(parameters());
    }

    @Nonnull
    @Property(type = PropertyType.COMPUTED)
    default Iterable<String> caseInsensitiveHeaders() {
      return caseInsensitive(headers());
    }

    private Iterable<String> caseInsensitive(Set<String> values) {
      return Loop.map(values, Ascii::toLowerCase);
    }

  }

}
