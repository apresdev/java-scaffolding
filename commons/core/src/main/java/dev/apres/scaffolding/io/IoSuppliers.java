package dev.apres.scaffolding.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import com.google.common.base.Joiner;
import com.google.common.base.StandardSystemProperty;
import com.google.common.reflect.ClassPath.ResourceInfo;
import com.google.re2j.Pattern;
import io.github.classgraph.Resource;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.io.StreamWrapper.InputStreamWrapper;
import dev.apres.scaffolding.io.StreamWrapper.OutputStreamWrapper;
import dev.apres.scaffolding.message.SimpleMessage;

/**
 * Utility to create {@link InputStreamSupplier} and {@link OutputStreamSupplier}.
 */
public final class IoSuppliers {

  private static final String LINE_SEPARATOR = Optional.ofNullable(StandardSystemProperty.LINE_SEPARATOR.value())
      .orElse("\n");
  /* default */ static final Pattern NEW_LINE = Pattern.compile("\\r?\\n|\\r");
  /* default */ static final byte[] LINE_SEPARATOR_BYTES = LINE_SEPARATOR.getBytes(Defaults.DEFAULT_CHARSET);
  /* default */ static final Joiner LINE_JOINER = Joiner.on(LINE_SEPARATOR);

  private IoSuppliers() {
    throw new AssertionError();
  }

  /**
   * Creates an {@link InputStreamSupplier} from an {@link InputStream}.
   *
   * @param stream the input stream
   * @return the input stream supplier
   */
  @Nonnull
  public static InputStreamSupplier from(@Nonnull InputStream stream) {
    return new InputStreamWrapper(stream::toString, LazyReference.computed(stream));
  }

  /**
   * Creates an {@link InputStreamSupplier} from an {@link InputStream}.
   *
   * @param stream the input stream
   * @return the input stream supplier
   */
  @Nonnull
  public static InputStreamSupplier input(@Nonnull Supplier<? extends InputStream> stream) {
    return new InputStreamWrapper(stream::toString, LazyReference.reference(stream));
  }

  /**
   * Creates an {@link InputStreamSupplier} reading from the provided resource.
   *
   * @param resource the resource to read from
   * @return the input stream supplier
   */
  @Nonnull
  public static InputStreamSupplier from(@Nonnull ResourceInfo resource) {
    return fromResource(resource, r -> r.asByteSource().openStream());
  }

  /**
   * Creates an {@link InputStreamSupplier} reading from the provided resource.
   *
   * @param resource the resource to read from
   * @return the input stream supplier
   */
  @Nonnull
  public static InputStreamSupplier from(@Nonnull Resource resource) {
    return fromResource(resource, r -> r.getURL().openStream());
  }

  /**
   * Creates an {@link InputStreamSupplier} reading from the provided path.
   *
   * @param path the path to read from
   * @return the input stream supplier
   */
  @Nonnull
  public static InputStreamSupplier input(@Nonnull Path path) {
    return new InputStreamWrapper(path::toString, LazyReference.reference(() -> {
      try {
        return Files.newInputStream(path);
      } catch (IOException e) {
        throw new IoStreamException(SimpleMessage.of("Error opening input stream for {}", path), e);
      }
    }));
  }

  /**
   * Creates an {@link OutputStreamSupplier} from an {@link OutputStream}.
   *
   * @param stream the output stream
   * @return the output stream supplier
   */
  @Nonnull
  public static OutputStreamSupplier from(@Nonnull OutputStream stream) {
    return new OutputStreamWrapper(stream::toString, LazyReference.computed(stream));
  }

  /**
   * Creates an {@link OutputStreamSupplier} from an {@link OutputStream}.
   *
   * @param stream the output stream
   * @return the output stream supplier
   */
  @Nonnull
  public static OutputStreamSupplier output(@Nonnull Supplier<? extends OutputStream> stream) {
    return new OutputStreamWrapper(stream::toString, LazyReference.reference(stream));
  }

  /**
   * Creates an {@link OutputStreamSupplier} writing to the provided path.
   *
   * @param path the path to write to
   * @return the output stream supplier
   */
  @Nonnull
  public static OutputStreamSupplier output(@Nonnull Path path) {
    return new OutputStreamWrapper(path::toString, LazyReference.reference(() -> {
      try {
        return Files.newOutputStream(path);
      } catch (IOException e) {
        throw new IoStreamException(SimpleMessage.of("Error opening output stream for {}", path), e);
      }
    }));
  }

  @Nonnull
  private static <R> InputStreamSupplier fromResource(@Nonnull R resource, @Nonnull ResourceStreamProvider<R> provider) {
    return new InputStreamWrapper(resource::toString, LazyReference.reference(() -> {
      try {
        return provider.openStream(resource);
      } catch (IOException e) {
        throw new IoStreamException(SimpleMessage.of("Error opening stream for {}", resource), e);
      }
    }));
  }

  @FunctionalInterface
  private interface ResourceStreamProvider<R> {

    InputStream openStream(R resource) throws IOException;

  }

}
