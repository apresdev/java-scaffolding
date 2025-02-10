package dev.apres.scaffolding.rest.javalin.admin;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.lifecycle.Dependency;
import dev.apres.scaffolding.lifecycle.Dependency.Status;
import dev.apres.scaffolding.rest.javalin.TestRest;
import dev.apres.scaffolding.util.Loop;
import dev.apres.scaffolding.util.Loop.MapOption;

class HealthCheckTest extends TestRest {

  @AfterEach
  void afterEach() throws Exception {
    var components = getField(this, TestRestComponent.class);
    var dependencies = getField(components.dependencyRegistry(), Set.class);
    dependencies.clear();
  }

  @Test
  void testHealthCheck() throws Exception {
    assertResponse(request("v1/health", deserializedBody(String.class)), 200, "ok");
  }

  @Test
  void testDependencyCheck() throws Exception {
    var components = getField(this, TestRestComponent.class);
    Dependency dep1 = () -> new Status(
        getClass(),
        "dep1",
        true
    );
    Dependency dep2 = () -> new Status(
        getClass(),
        "dep2",
        true
    );
    components.dependencyRegistry().register(dep1);
    components.dependencyRegistry().register(dep2);
    HttpResponse<Object> response = request("v1/dependency-check", deserializedBody(Object.class));
    Truth.assertThat(response.statusCode()).isEqualTo(200);
    Object depCheck = response.body();
    Truth.assertThat((boolean) ((Map<?, ?>) depCheck).get("healthy")).isTrue();
    List<Object> statuses = (List<Object>) ((Map<?, ?>) depCheck).get("dependenciesStatus");
    Truth.assertThat(statuses).hasSize(2);
    Map<String, Object> statusByName = Loop.mapToMap(
        statuses,
        o -> (String) ((Map<?, ?>) o).get("name"),
        Function.identity(),
        EnumFlags.of(MapOption.MUTABLE)
    );
    Truth.assertThat((boolean) ((Map<?, ?>) statusByName.remove("dep1")).get("healthy")).isTrue();
    Truth.assertThat((boolean) ((Map<?, ?>) statusByName.remove("dep2")).get("healthy")).isTrue();
  }

  @Test
  void testDependencyCheckError() throws Exception {
    var components = getField(this, TestRestComponent.class);
    Dependency dep1 = () -> new Status(
        getClass(),
        "dep1",
        true
    );
    Dependency dep2 = () -> new Status(
        getClass(),
        "dep2",
        false,
        "error",
        null
    );
    Dependency dep3 = () -> {
      throw new RuntimeException("error");
    };
    components.dependencyRegistry().register(dep1);
    components.dependencyRegistry().register(dep2);
    components.dependencyRegistry().register(dep3);
    HttpResponse<Object> response = request("v1/dependency-check", deserializedBody(Object.class));
    Truth.assertThat(response.statusCode()).isEqualTo(500);
    Object depCheck = response.body();
    Truth.assertThat((boolean) ((Map<?, ?>) depCheck).get("healthy")).isFalse();
    List<Object> statuses = (List<Object>) ((Map<?, ?>) depCheck).get("dependenciesStatus");
    Truth.assertThat(statuses).hasSize(3);
    Map<String, Object> statusByName = Loop.mapToMap(
        statuses,
        o -> (String) ((Map<?, ?>) o).get("name"),
        Function.identity(),
        EnumFlags.of(MapOption.MUTABLE)
    );
    Truth.assertThat((boolean) ((Map<?, ?>) statusByName.remove("dep1")).get("healthy")).isTrue();
    Truth.assertThat((boolean) ((Map<?, ?>) statusByName.remove("dep2")).get("healthy")).isFalse();
    Map<?, ?> dep3Status = (Map<?, ?>) statusByName.values().iterator().next();
    Truth.assertThat((boolean) dep3Status.get("healthy")).isFalse();
    Truth.assertThat(dep3Status.get("error")).isNotNull();
  }

}
