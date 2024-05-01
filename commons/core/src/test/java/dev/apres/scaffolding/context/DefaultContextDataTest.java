package dev.apres.scaffolding.context;

import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

@SuppressWarnings({ "cast", "unchecked" })
class DefaultContextDataTest extends BaseTest implements TestModelObject<DefaultContextData> {

  @Override
  public InstanceWrapper<DefaultContextData> instances() {
    DefaultContextData other = new DefaultContextData();
    other.set("k1", "v1").addToMdc();
    return new InstanceWrapper<>(
        () -> {
          DefaultContextData context = new DefaultContextData();
          context.set("k1", "v1").addToMdc();
          context.set("k2", 2);
          context.set("k3", true);
          context.set("k4", List.of("a", "b", "c"));
          context.getOrCreate("nested", () -> {
            ContextData nested = new DefaultContextData();
            nested.set("k1", "nested").addToMdc();
            return nested;
          });
          return context;
        },
        other
    );
  }

  @Test
  void testCopy() throws Exception {
    ContextData context = instances().instance1();
    ContextData copy = context.copy();
    Truth.assertThat((String) copy.get("k1")).isEqualTo("v1");
    Truth.assertThat((int) copy.get("k2")).isEqualTo(2);
    Truth.assertThat((boolean) copy.get("k3")).isTrue();
    Truth.assertThat((List<String>) copy.get("k4")).containsExactly("a", "b", "c");
    Truth.assertThat((ContextData) copy.get("nested")).isEqualTo(context.get("nested"));
    Truth.assertThat((ContextData) copy.get("nested")).isNotSameInstanceAs(context.get("nested"));

    context.set("other", "value");
    Truth.assertThat((Object) copy.get("other")).isNull();
  }

}
