package dev.apres.scaffolding.context;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.slf4j.MDC;

import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

@SuppressWarnings({ "cast", "unchecked" })
class ContextTest extends BaseTest implements TestUtilities {

  private MockedStatic<MDC> mdc;

  @BeforeEach
  void beforeEach() throws Exception {
    mdc = staticMock(MDC.class);
  }

  @Test
  void testContext() throws Exception {
    ContextData context = Context.get();
    context.set("str", "v1").addToMdc();
    mdc.verify(() -> MDC.put("str", "v1"));
    context.set("num", 123);
    context.set("bool", true);
    List<String> list = Lists.newArrayList("a", "b", "c");
    context.set("list", list);
    ContextData nested = context.getOrCreate("nested");
    nested.set("str", "v2").addToMdc();

    list.add("d");

    Truth.assertThat((String) Context.get().get("str")).isEqualTo("v1");
    Truth.assertThat((int) Context.get().get("num")).isEqualTo(123);
    Truth.assertThat((boolean) Context.get().get("bool")).isTrue();
    Truth.assertThat((List<String>) Context.get().get("list")).containsExactly("a", "b", "c");
    Truth.assertThat((ContextData) Context.get().get("nested")).isEqualTo(nested);

    AtomicBoolean check = new AtomicBoolean();
    Thread thread = new Thread(() -> {
      Truth.assertThat((Object) Context.get().get("str")).isNull();
      Truth.assertThat((Object) Context.get().get("num")).isNull();
      Truth.assertThat((Object) Context.get().get("bool")).isNull();
      Truth.assertThat((Object) Context.get().get("list")).isNull();
      Truth.assertThat((Object) Context.get().get("nested")).isNull();

      Context.get().set("thread", "value");
      Truth.assertThat((String) Context.get().get("thread")).isEqualTo("value");
      check.set(true);
    });
    thread.start();
    thread.join();
    Truth.assertThat(check.get()).isTrue();
    Truth.assertThat((String) Context.get().get("thread")).isNull();

    context.remove("str");
    Truth.assertThat((Object) Context.get().get("str")).isNull();
    Truth.assertThat((int) Context.get().get("num")).isEqualTo(123);
    Truth.assertThat((boolean) Context.get().get("bool")).isTrue();
    Truth.assertThat((List<String>) Context.get().get("list")).containsExactly("a", "b", "c");
    Truth.assertThat((ContextData) Context.get().get("nested")).isEqualTo(nested);

    context.clear();
    Truth.assertThat((Object) Context.get().get("str")).isNull();
    Truth.assertThat((Object) Context.get().get("num")).isNull();
    Truth.assertThat((Object) Context.get().get("bool")).isNull();
    Truth.assertThat((Object) Context.get().get("list")).isNull();
    Truth.assertThat((Object) Context.get().get("nested")).isNull();

    // also check the actual context data was clearer
    Truth.assertThat((Object) context.get("str")).isNull();
    Truth.assertThat((Object) context.get("num")).isNull();
    Truth.assertThat((Object) context.get("bool")).isNull();
    Truth.assertThat((Object) context.get("list")).isNull();
    Truth.assertThat((Object) context.get("nested")).isNull();
  }

  @Test
  void testClear() throws Exception {
    Context.get().set("k", "v");
    Truth.assertThat((String) Context.get().get("k")).isEqualTo("v");
    Context.reset();
    Truth.assertThat((String) Context.get().get("k")).isNull();
    mdc.verify(MDC::clear);
  }

  @Test
  void testConfigure() throws Exception {
    ContextData defaultContext = new DefaultContextData();
    defaultContext.set("k1", "v1").addToMdc();
    defaultContext.set("k2", "v2");
    Context.configure(defaultContext);
    defaultContext.set("k3", "v3");
    Truth.assertThat((String) Context.get().get("k1")).isEqualTo("v1");
    Truth.assertThat((String) Context.get().get("k2")).isEqualTo("v2");
    Truth.assertThat((String) Context.get().get("k3")).isNull();

    mdc.verify(() -> MDC.put("k1", "v1"), times(2));
  }

  @Test
  void testRestore() throws Exception {
    ContextData context = new DefaultContextData();
    context.set("k1", "v1").addToMdc();
    context.set("k2", "v2");
    Context.restore(context);
    Truth.assertThat((String) Context.get().get("k1")).isEqualTo("v1");
    Truth.assertThat((String) Context.get().get("k2")).isEqualTo("v2");
    mdc.verify(() -> MDC.put("k1", "v1"), times(2));
  }

  @Test
  void testRestoreWithNestedMdc() throws Exception {
    ContextData context = new DefaultContextData();
    context.set("k1", "v1").addToMdc();
    context.set("k2", "v2");
    ContextData nested = context.getOrCreate("k3", DefaultContextData::new);
    nested.set("n1", "val").addToMdc();
    Context.restore(context);
    Truth.assertThat((String) Context.get().get("k1")).isEqualTo("v1");
    Truth.assertThat((String) Context.get().get("k2")).isEqualTo("v2");
    Truth.assertThat((Object) Context.get().get("k3")).isEqualTo(nested.copy(new Property("k3"), false));
    mdc.verify(() -> MDC.put("k1", "v1"), times(2));
    mdc.verify(() -> MDC.put("k3.n1", "val"), times(2));
  }

}
