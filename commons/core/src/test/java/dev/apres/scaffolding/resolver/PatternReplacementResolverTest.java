package dev.apres.scaffolding.resolver;

import java.util.Map;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.resolver.Resolver.MissingReference;
import dev.apres.scaffolding.test.BaseTest;

class PatternReplacementResolverTest extends BaseTest {

  private static final ResolverWrapper NO_PREFIX_DIFFERENT_CHARS = new ResolverWrapper('{', '}', ':');
  private static final ResolverWrapper NO_PREFIX_SAME_CHARS = new ResolverWrapper('#', '#', ':');
  private static final ResolverWrapper PREFIX_SAME_CHARS = new ResolverWrapper('$', '#', '#', ':');
  private static final ResolverWrapper PREFIX_DIFFERENT_CHARS = new ResolverWrapper('$', '{', '}', ':');

  @ParameterizedTest(name = "{0}: {2} -> {3}")
  @MethodSource("testCases")
  void testResolve(String name, ResolverWrapper wrapper, String source, String expected) {
    Truth.assertThat(wrapper.resolver.resolve(source)).isEqualTo(expected);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("resolvers")
  void testResolveMissing(String name, ResolverWrapper wrapper) throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> wrapper.resolver.resolve(wrapper.reference("k3")));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Missing replacement value for 'k3'");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("resolvers")
  void testResolveMissingPreserve(String name, ResolverWrapper wrapper) throws Exception {
    Truth.assertThat(wrapper.resolver.resolve(wrapper.reference("missing"), Resolver.PRESERVE)).isEqualTo(wrapper.reference("missing"));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("resolvers")
  void testResolveMissingEmpty(String name, ResolverWrapper wrapper) throws Exception {
    Truth.assertThat(wrapper.resolver.resolve(wrapper.reference("missing"), Resolver.EMPTY)).isEqualTo("");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("resolvers")
  void testResolveNestedMissingPreserve(String name, ResolverWrapper wrapper) throws Exception {
    Truth.assertThat(wrapper.resolver.resolve(wrapper.reference("missing1", wrapper.reference("missing2")), Resolver.PRESERVE))
        .isEqualTo(wrapper.reference("missing2"));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("missingReferences")
  void testResolveToSelf(String name, String behaviour, ResolverWrapper wrapper, MissingReference missingReference) throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> wrapper.resolver.resolve(wrapper.reference("self"), missingReference)
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Loop in reference resolution: self -> self");
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("missingReferences")
  void testResolveLoop(String name, String behaviour, ResolverWrapper wrapper, MissingReference missingReference) throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> wrapper.resolver.resolve(wrapper.reference("loop1"), missingReference)
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Loop in reference resolution: loop1 -> loop2 -> loop1");
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("missingReferences")
  void testParameterizedReference(String name, String behaviour, ResolverWrapper wrapper, MissingReference missingReference) throws Exception {
    if (wrapper.resolver != NO_PREFIX_SAME_CHARS.resolver) {
      // this can't work without a prefix if open and close chars are the same
      Truth.assertThat(wrapper.resolver.resolve(wrapper.reference("k" + wrapper.reference("index")), missingReference)).isEqualTo("v1");
    }
  }

  @Test
  void testDeeplyNestedValue() throws Exception {
    Resolver resolver = new PatternReplacementResolver('$', '{', '}', ':', Map.of(
        "k1", "{k2}",
        "k2", "{k3}",
        "k3", "{k4}",
        "k4", "{k5}",
        "k5", "{k6}",
        "k6", "{k7}",
        "k7", "{k8}",
        "k8", "{k9}",
        "k9", "{k10}",
        "k10", "{k11}"
    )::get);
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> resolver.resolve("$$$$$$$$$$${k1}"));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Preventing too deeply nested reference resolution, resolved $$$$$$$$$$${k1} to ${k11} after 10 rounds, giving up");
  }

  @Test
  void testDeeplyNestedReference() throws Exception {
    Resolver resolver = new PatternReplacementResolver('$', '{', '}', ':', Map.of(
        "k1", "${k2}",
        "k2", "${k3}",
        "k3", "${k4}",
        "k4", "${k5}",
        "k5", "${k6}",
        "k6", "${k7}",
        "k7", "${k8}",
        "k8", "${k9}",
        "k9", "${k10}",
        "k10", "${k11}"
    )::get);
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> resolver.resolve("${k1}"));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Preventing too deeply nested reference resolution of k1 -> k2 -> k3 -> k4 -> k5 -> k6 -> k7 -> k8 -> k9 -> k10 -> k11");
  }

  @Test
  void testResolveMultiple() throws Exception {
    Resolver resolver = new PatternReplacementResolver('$', '{', '}', ':', Map.of(
        "k1", "v1",
        "k2", "v2"
    )::get);
    Truth.assertThat(resolver.resolve("${k1}, ${k2}")).isEqualTo("v1, v2");
  }

  @Test
  void testResolveMultipleWithDefaultValue() throws Exception {
    Resolver resolver = new PatternReplacementResolver('$', '{', '}', ':', Map.of(
        "k1", "v1",
        "k2", "v2"
    )::get);
    // here the default value is assumed to be a}, ${k2:b
    // we could modify the regex to better identify this edge case, but it would become tricky to then also handle things like
    // nested defaults: ${k1:${k2:default}}
    // or default values with the separator char: ${k1:a{b} or ${k1:a}b} or other variance
    Truth.assertThat(resolver.resolve("${k1:a}, ${k2:b}")).isEqualTo("v1");
  }

  private static Stream<Arguments> resolvers() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("noPrefixDifferenceOpenAndCloseChar", NO_PREFIX_DIFFERENT_CHARS))
        .add(Arguments.of("noPrefixSameOpenAndCloseChar", NO_PREFIX_SAME_CHARS))
        .add(Arguments.of("prefixDifferenceOpenAndCloseChar", PREFIX_DIFFERENT_CHARS))
        .add(Arguments.of("prefixSameOpenAndCloseChar", PREFIX_SAME_CHARS))
        .build();
  }

  private static Stream<Arguments> testCases() {
    Stream.Builder<Arguments> stream = Stream.builder();
    resolvers().forEach(arg -> {
      String name = (String) arg.get()[0];
      ResolverWrapper wrapper = (ResolverWrapper) arg.get()[1];
      stream.add(Arguments.of(name, wrapper, "value", "value"));
      stream.add(Arguments.of(name, wrapper, wrapper.reference("k1"), "v1"));
      stream.add(Arguments.of(name, wrapper, wrapper.reference("k1", "default"), "v1"));
      stream.add(Arguments.of(name, wrapper, Messages.format("before {} after", wrapper.reference("k1")), "before v1 after"));
      stream.add(Arguments.of(
          name,
          wrapper,
          Messages.format("before {} after {}", wrapper.reference("k1"), wrapper.reference("k2")),
          "before v1 after v2"
      ));
      stream.add(Arguments.of(
          name,
          wrapper,
          Messages.format("a {} b {} c", wrapper.reference("k1"), wrapper.reference("k1")),
          "a v1 b v1 c"
      ));
      stream.add(Arguments.of(name, wrapper, wrapper.reference("missing", "default"), "default"));
      stream.add(Arguments.of(name, wrapper, wrapper.reference("missing", wrapper.open + "default"), wrapper.open + "default"));
      stream.add(Arguments.of(name, wrapper, wrapper.reference("missing", wrapper.close + "default"), wrapper.close + "default"));
      stream.add(Arguments.of(name, wrapper, wrapper.reference("missing", ":default"), ":default"));
      stream.add(Arguments.of(name, wrapper, wrapper.reference("missing", ""), ""));
      stream.add(Arguments.of(name, wrapper, wrapper.reference("recursive"), "v1"));
      stream.add(Arguments.of(name, wrapper, wrapper.reference("missing1", wrapper.reference("k1", "default")), "v1"));
      stream.add(Arguments.of(name, wrapper, wrapper.reference("missing1", wrapper.reference("missing2", "default")), "default"));
    });
    return stream.build();
  }

  private static Stream<Arguments> missingReferences() {
    Stream.Builder<Arguments> stream = Stream.builder();
    resolvers().forEach(arg -> {
      String name = (String) arg.get()[0];
      ResolverWrapper wrapper = (ResolverWrapper) arg.get()[1];
      stream.add(Arguments.of(name, "fail", wrapper, Resolver.FAIL));
      stream.add(Arguments.of(name, "preserve", wrapper, Resolver.PRESERVE));
      stream.add(Arguments.of(name, "empty", wrapper, Resolver.EMPTY));
    });
    return stream.build();
  }

  private static class ResolverWrapper {

    private final Resolver resolver;
    private final String prefix;
    private final char open;
    private final char close;

    ResolverWrapper(char open, char close, char separator) {
      super();
      this.prefix = "";
      this.open = open;
      this.close = close;
      this.resolver = new PatternReplacementResolver(open, close, separator, replacements(prefix, open, close)::get);
    }

    ResolverWrapper(char prefix, char open, char close, char separator) {
      super();
      this.prefix = String.valueOf(prefix);
      this.open = open;
      this.close = close;
      this.resolver = new PatternReplacementResolver(prefix, open, close, separator, replacements(this.prefix, open, close)::get);
    }

    String reference(String key) {
      return reference(prefix, open, close, key);
    }

    String reference(String key, String defaultValue) {
      return Messages.format("{}{}{}:{}{}", prefix, open, key, defaultValue, close);
    }

    private static Map<String, String> replacements(String prefix, char open, char close) {
      return Map.of(
          "k1", "v1",
          "k2", "v2",
          "recursive", reference(prefix, open, close, "k1"),
          "index", "1",
          "loop1", reference(prefix, open, close, "loop2"),
          "loop2", reference(prefix, open, close, "loop1"),
          "self", reference(prefix, open, close, "self")
      );
    }

    private static String reference(String prefix, char open, char close, String key) {
      return Messages.format("{}{}{}{}", prefix, open, key, close);
    }

  }

}
