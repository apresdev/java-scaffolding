package dev.apres.scaffolding.rest.javalin.observability;

import java.io.ByteArrayOutputStream;
import java.io.UnsupportedEncodingException;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.base.Ascii;
import com.google.common.collect.Maps;
import com.google.re2j.Pattern;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.RequestLogger;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.event.Level;

import dev.apres.scaffolding.config.ConfigChangedEvent;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.pubsub.Subscriber;
import dev.apres.scaffolding.rest.RestConfig.RestLogConfig;
import dev.apres.scaffolding.rest.javalin.observability.JavalinObservabilityModule.AdminEndpoint;
import dev.apres.scaffolding.unit.DurationUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

@Singleton
/* default */ class LoggingFilter extends LogAwareSingleton implements RequestLogger, Subscriber<ConfigChangedEvent> {

  private static final String ENTRY_SEPARATOR = "\n  ";
  private static final String VALUE_SEPARATOR = ": ";
  private static final String DEFAULT_ADMIN_PATH = "/admin/.*";

  /* default */static final String REQUEST_BODY_BUFFER = "__REQUEST_BODY_BUFFER";
  /* default */static final String RESPONSE_BODY_BUFFER = "__RESPONSE_BODY_BUFFER";

  private final Pattern adminEndpoints;
  private RestLogConfig logConfig;

  @Inject
  /* default */ LoggingFilter(@AdminEndpoint Set<String> adminEndpoints) {
    super();
    StringBuilder regex = new StringBuilder();
    if (adminEndpoints.isEmpty()) {
      regex.append(DEFAULT_ADMIN_PATH);
    } else {
      for (String adminEndpoint : adminEndpoints) {
        if (!regex.isEmpty()) {
          regex.append('|');
        }
        regex.append(Messages.format("({})", adminEndpoint));
      }
    }
    this.adminEndpoints = Pattern.compile(regex.toString());
  }

  @Override
  public void handle(@Nonnull Context context, @Nonnull Float executionTimeMs) throws Exception {
    ContextFilter.runWithContext(context, () -> internalHandle(context, executionTimeMs));
  }

  @Override
  public void onEvent(@Nonnull ConfigChangedEvent event) {
    this.logConfig = event.newConfig();
  }

  @Inject
    /* default */ void configure(RestLogConfig logConfig) {
    this.logConfig = logConfig;
    logConfig.register(this);
  }

  private void internalHandle(@Nonnull Context context, @Nonnull Float executionTimeMs) {
    context.header(HeaderFilter.TIME, new UnitQuantity<>(executionTimeMs, DurationUnit.MILLI).userFriendly());

    HttpStatus status = context.status();
    String path = context.path();
    Level level;
    if (status.isError()) {
      level = logConfig.failure();
    } else if (adminEndpoints.matches(path)) {
      level = logConfig.admin();
    } else {
      level = logConfig.success();
    }
    if (log().isEnabledForLevel(level)) {
      log().atLevel(level).log("""
                               Received request from {}:
                               {} {}{}
                               {}
                               {}
                               """,
                               context.ip(),
                               context.method(), path, queryString(context.queryParamMap()),
                               mapToString(context.headerMap(), logConfig.obfuscation().caseInsensitiveHeaders()),
                               body(context, REQUEST_BODY_BUFFER)
      );

      log().atLevel(level).log(
          """
          Sending response:
          {}
          {}
          {}
          """,
          status,
          mapToString(responseHeaders(context.res()), logConfig.obfuscation().caseInsensitiveHeaders()),
          body(context, RESPONSE_BODY_BUFFER)
      );
    }
  }

  private String queryString(Map<String, ?> values) {
    if (values.isEmpty()) {
      return "";
    }
    return Messages.format("?{}", mapToString(values, logConfig.obfuscation().caseInsensitiveParameters()));
  }

  private String mapToString(Map<String, ?> values, Iterable<String> keysToObfuscate) {
    StringBuilder sb = new StringBuilder();
    for (Entry<String, ?> entry : new TreeMap<>(values).entrySet()) {
      Object value;
      if (obfuscate(entry.getKey(), keysToObfuscate)) {
        value = logConfig.obfuscation().mask();
      } else {
        value = entry.getValue();
      }
      sb.append(ENTRY_SEPARATOR).append(entry.getKey()).append(VALUE_SEPARATOR).append(value);
    }
    return sb.toString();
  }

  private boolean obfuscate(String nane, Iterable<String> keysToObfuscate) {
    for (String key : keysToObfuscate) {
      if (key.equals(Ascii.toLowerCase(nane))) {
        return true;
      }
    }
    return false;
  }

  private String body(Context context, String attribute) {
    if (logConfig.maxBodyLength() <= 0) {
      return "";
    }
    ByteArrayOutputStream body = context.attribute(attribute);
    try {
      return body.toString(context.characterEncoding());
    } catch (UnsupportedEncodingException e) {
      log().warn("Error logging body", e);
      return body.toString();
    }
  }

  private Map<String, Collection<String>> responseHeaders(HttpServletResponse response) {
    Map<String, Collection<String>> headers = Maps.newHashMap();
    for (String headerName : response.getHeaderNames()) {
      headers.put(headerName, response.getHeaders(headerName));
    }
    return headers;
  }

}
