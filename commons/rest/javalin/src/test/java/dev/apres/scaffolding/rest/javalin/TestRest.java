package dev.apres.scaffolding.rest.javalin;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodySubscriber;
import java.net.http.HttpResponse.BodySubscribers;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Singleton;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.google.common.collect.ImmutableSet;
import com.google.common.truth.Truth;
import dagger.Component;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.Multibinds;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.router.Endpoint;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import okhttp3.Request;
import okhttp3.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config._EmptyAppConfig;
import dev.apres.scaffolding.config.common.ToggleConfig.State;
import dev.apres.scaffolding.config.manager.ConfigManager;
import dev.apres.scaffolding.config.manager.ConfigManagerModule.Config;
import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.lifecycle.DependencyModule;
import dev.apres.scaffolding.lifecycle.DependencyRegistry;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.TerminatorModule;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.monitoring.MetricExporter;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.rest.RestConfig;
import dev.apres.scaffolding.rest.RestConfig.RestLogConfig;
import dev.apres.scaffolding.rest.RestServer;
import dev.apres.scaffolding.rest._PathBasedConfig;
import dev.apres.scaffolding.rest._RestConfig;
import dev.apres.scaffolding.rest._RestLogConfig;
import dev.apres.scaffolding.rest.auth.AuthConfig;
import dev.apres.scaffolding.rest.auth.NoAuthModule.NoAuthzModule;
import dev.apres.scaffolding.rest.auth.jwt.JwtAuthConfig;
import dev.apres.scaffolding.rest.auth.jwt.JwtModule;
import dev.apres.scaffolding.rest.auth.jwt._JwtAuthConfig;
import dev.apres.scaffolding.rest.auth.jwt._JwtConfig;
import dev.apres.scaffolding.rest.javalin.error.JavalinExceptionModule;
import dev.apres.scaffolding.serde.Deserializer.ByteSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerdeException;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule.Yaml;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.tracing.otel.OtelModule.OtelDefaultModule;
import dev.apres.scaffolding.tracing.otel.OtelTracingConfig;
import dev.apres.scaffolding.tracing.otel.OtelTracingConfig.OtelConfig;
import dev.apres.scaffolding.tracing.otel._OtelTracingConfig;
import dev.apres.scaffolding.type.TypeWrapper;
import dev.apres.scaffolding.unit.ByteUnit;
import dev.apres.scaffolding.unit.UnitQuantity;
import dev.apres.scaffolding.version.Version;

@SuppressWarnings("PMD.CouplingBetweenObjects")
public abstract class TestRest extends BaseTest implements TestDates, TestWithJacksonPolymorphism {

  private static final byte[] EMPTY_BYTES = new byte[0];
  private TestRestComponent restComponent;
  private RestServer restServer;
  private HttpClient httpClient;

  @BeforeEach
  void beforeEachRest() throws Exception {
    restComponent = restComponent();
    restServer = new JavalinRestServer(
        restConfig(),
        ImmutableSet.<Consumer<JavalinConfig>>builder()
            .addAll(restComponent.configConsumers())
            .addAll(configConsumers())
            .build(),
        ImmutableSet.<Endpoint>builder()
            .addAll(restComponent.endpoints())
            .addAll(endpoints())
            .build(),
        ImmutableSet.<OrderedHandler>builder()
            .addAll(restComponent.handlers())
            .addAll(handlers())
            .build(),
        ImmutableSet.<Consumer<Javalin>>builder()
            .addAll(restComponent.appConsumers())
            .addAll(appConsumers())
            .build()
    );
    restServer.register(restComponent.terminator());
    restServer.init();

    httpClient = HttpClient.newHttpClient();
  }

  @AfterEach
  void afterEachRest() throws Exception {
    restServer.terminate();
  }

  protected Javalin createJavalinApp() {
    return JavalinRestServer.create(
        restComponent.configConsumers(),
        restComponent.endpoints(),
        restComponent.handlers(),
        restComponent.appConsumers()
    );
  }

  protected RestConfig restConfig() {
    return _RestConfig.builder().port(0).build();
  }

  protected Set<Consumer<JavalinConfig>> configConsumers() {
    return Set.of();
  }

  protected Set<Endpoint> endpoints() {
    return Set.of();
  }

  protected Set<OrderedHandler> handlers() {
    return Set.of();
  }

  protected Set<Consumer<Javalin>> appConsumers() {
    return Set.of();
  }

  protected TestRestComponent restComponent() {
    return DaggerTestRest_TestRestComponent.create();
  }

  protected RestServer restServer() {
    return restServer;
  }

  protected int port() throws Exception {
    return getField(restServer, Javalin.class).port();
  }

  protected URI uri(String path) throws Exception {
    return URI.create(Messages.format("http://localhost:{}/{}", port(), path));
  }

  protected Serde json() {
    return LogAwareSingleton.build(restComponent::json);
  }

  protected Serde yaml() {
    return LogAwareSingleton.build(restComponent::yaml);
  }

  protected BodySubscriber<String> stringBody() {
    return BodySubscribers.ofString(Defaults.DEFAULT_CHARSET);
  }

  protected BodySubscriber<InputStream> streamBody() {
    return BodySubscribers.ofInputStream();
  }

  protected <T> BodySubscriber<T> deserializedBody(Class<T> type) {
    return deserializedBody(TypeWrapper.of(type));
  }

  protected <T> BodySubscriber<T> deserializedBody(TypeWrapper type) {
    return BodySubscribers.mapping(streamBody(), inputStream -> {
      byte[] data = EMPTY_BYTES;
      try {
        data = IoSuppliers.from(inputStream).readAsBytes();
        return json().deserialize(new ByteSerializedInput(data), type);
      } catch (SerdeException | IOException e) {
        throw new AssertionError("Error deserializing response body: " + new String(data, Defaults.DEFAULT_CHARSET), e);
      }
    });
  }

  protected JWTCreator.Builder jwt(String user) {
    return jwt(user, "test");
  }

  protected JWTCreator.Builder jwt(String user, String tenant) {
    return JWT.create()
        .withIssuer("http://apres.dev")
        .withClaim("user", user)
        .withClaim("tenant", tenant);
  }

  protected String sign(JWTCreator.Builder jwt) {
    return jwt.sign(Algorithm.HMAC256("secret"));
  }

  protected Consumer<Request.Builder> auth(String user) {
    return auth(jwt(user));
  }

  protected Consumer<Request.Builder> auth(JWTCreator.Builder jwt) {
    return req -> req.header("authorization", "Bearer " + sign(jwt));
  }

  protected <T> HttpResponse<T> request(String path, BodySubscriber<T> bodySubscriber) throws Exception {
    return request(uri(path), bodySubscriber);
  }

  protected <T> HttpResponse<T> request(URI uri, BodySubscriber<T> bodySubscriber) throws Exception {
    return request(HttpRequest.newBuilder(uri).build(), bodySubscriber);
  }

  protected <T> HttpResponse<T> request(HttpRequest request, BodySubscriber<T> bodySubscriber) throws Exception {
    return httpClient.send(request, response -> bodySubscriber);
  }

  protected <T> void assertResponse(HttpResponse<? extends T> response, int status, T expected) throws Exception {
    T body = response.body();
    Truth.assertWithMessage("Response with body " + body).that(response.statusCode()).isEqualTo(status);
    Truth.assertThat(body).isEqualTo(expected);
  }

  protected void assertResponse(Response response, int status, String expected) throws Exception {
    String body = response.body().string();
    Truth.assertWithMessage("Response with body " + body).that(response.code()).isEqualTo(status);
    Truth.assertThat(body).isEqualTo(expected);
  }

  protected <T> void assertResponse(Response response, int status, Class<T> type, T expected) throws Exception {
    String body = response.body().string();
    Truth.assertWithMessage("Response with body " + body).that(response.code()).isEqualTo(status);
    var deserializedBody = json().deserialize(new StringSerializedInput(body), type);
    Truth.assertThat(deserializedBody).isEqualTo(expected);
  }

  protected <T> void assertResponse(Response response, int status, TypeWrapper type, T expected) throws Exception {
    String body = response.body().string();
    Truth.assertWithMessage("Response with body " + body).that(response.code()).isEqualTo(status);
    var deserializedBody = json().deserialize(new StringSerializedInput(body), type);
    Truth.assertThat(deserializedBody).isEqualTo(expected);
  }

  @Module(
      includes = {
          JavalinModule.class,
          DefaultJacksonModule.class,
          YamlModule.class,
          DatesModule.class,
          TerminatorModule.class,
          DependencyModule.class,
          OtelDefaultModule.class,
          JwtModule.class,
          NoAuthzModule.class,
          JavalinExceptionModule.class
      }
  )
  public interface TestRestModule {

    @Multibinds
    Map<String, MetricExporter> bindMetricExporters();

    @Provides
    @Singleton
    static MonitoringManager provideMonitoringManager() {
      return SimpleMeterRegistry::new;
    }

    @Provides
    @Config
    static Version provideVersion() {
      return new Version("1.2.3", "456", "2009-02-13T23:31:30.123", "rev");
    }

    @Provides
    static AppConfig provideAppConfig() {
      return _EmptyAppConfig.builder().process("test-rest").build();
    }

    @Provides
    static RestConfig provideRestConfig() {
      return _RestConfig.builder()
          .maxRequestLength(new UnitQuantity<>(10, ByteUnit.KILO))
          .log(_RestLogConfig.builder()
                   .maxBodyLength(100)
                   .build())
          .auth(_JwtAuthConfig.builder()
                    .addAuthentication(
                        _PathBasedConfig.builder()
                            .path("/auth/.*")
                            .state(State.ON)
                            .build()
                    )
                    .addAuthentication(
                        _PathBasedConfig.builder()
                            .path("/.*")
                            .state(State.OFF)
                            .build()
                    )
                    .userClaim("user")
                    .tenantClaim("tenant")
                    .addJwt(_JwtConfig.builder()
                                .issuer("http://apres.dev")
                                .hmac("secret")
                                .build())
                    .build())
          .build();
    }

    @Provides
    static RestLogConfig provideRestLogConfig(RestConfig config) {
      return config.log();
    }

    @Provides
    static AuthConfig provideAuthConfig(RestConfig config) {
      return config.auth();
    }

    @Provides
    static JwtAuthConfig provideJwtAuthConfig(RestConfig config) {
      return (JwtAuthConfig) config.auth();
    }

    @Provides
    static OtelTracingConfig provideOtelTracingConfig() {
      return _OtelTracingConfig.builder()
          .addBaggageToMdc("k1", "k2")
          .build();
    }

    @Provides
    static OtelConfig provideOtelConfig(OtelTracingConfig config) {
      return config.otel();
    }

    @Provides
    static ConfigManager provideConfigManager() {
      return new ConfigManager() {
        private AppConfig config = _EmptyAppConfig.builder().process("test").build();

        @Nonnull
        @Override
        public <C extends AppConfig> C config() {
          return (C) config;
        }

        @Override
        public void update(@Nonnull Property property, @Nullable Object value) {
          config = (AppConfig) config.with(property, value);
        }
      };
    }

  }

  @Component(modules = TestRestModule.class)
  @Singleton
  public interface TestRestComponent {

    Set<Consumer<JavalinConfig>> configConsumers();

    Set<Endpoint> endpoints();

    Set<OrderedHandler> handlers();

    Set<Consumer<Javalin>> appConsumers();

    Terminator terminator();

    DependencyRegistry dependencyRegistry();

    @Json
    Serde json();

    @Yaml
    Serde yaml();

  }

}
