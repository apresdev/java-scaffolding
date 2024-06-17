package dev.apres.scaffolding.type.comparator;

import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import com.google.common.collect.Lists;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.flags.Flags;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.property.Property;

public class Context {

  public static final ValueComparator DEFAULT_COMPARATOR = (obj, other, context) -> obj.equals(other) ? 0 : 1;

  public enum Option {
    /**
     * Collects the error messages in the context.
     */
    COLLECT_ERRORS,
    /**
     * Compares elements in a list in order.
     */
    IN_ORDER,
    /**
     * Falls back to comparing the {@link Object#toString()} of 2 values when the type is not supported.
     */
    STRING_FALLBACK
  }

  private final List<String> errors = Lists.newArrayList();
  private final Flags<Option> options;
  private final ValueComparator comparator;
  private final boolean collectErrors;
  private Property property = new Property(".", '/');

  public Context() {
    this(EnumFlags.of(Option.IN_ORDER));
  }

  public Context(@Nonnull Flags<Option> options) {
    this(options, DEFAULT_COMPARATOR);
  }

  public Context(@Nonnull Flags<Option> options, @Nonnull ValueComparator comparator) {
    super();
    this.options = options;
    this.comparator = comparator;
    this.collectErrors = options.has(Option.COLLECT_ERRORS);
  }

  public Flags<Option> options() {
    return options;
  }

  public void push(@Nonnull Object key) {
    property = property.nest(String.valueOf(key));
  }

  public void pop() {
    if (!property.isTopLevel()) {
      property = property.parent();
    }
  }

  public boolean collectErrors(boolean res) {
    return res || collectErrors;
  }

  public int compare(@Nonnull Object obj, @Nonnull Object other) {
    int res = comparator.compare(obj, other, this);
    if (res != 0 && options.has(Option.STRING_FALLBACK)) {
      res = comparator.compare(String.valueOf(obj), String.valueOf(other), this);
    }
    return record(res, obj, other);
  }

  @SuppressWarnings("PMD.GuardLogStatement")
  public int record(int res, @Nonnull Supplier<? extends Message> message) {
    if (res != 0) {
      error(message.get());
    }
    return Integer.compare(res, 0);
  }

  public int record(int res, Object value, Object expected) {
    return record(res, () -> SimpleMessage.of("Expecting {}, got {}", expected, value));
  }

  public void error(@Nonnull Message message) {
    if (collectErrors) {
      errors.add(Messages.format("{}: {}", property.name(), message));
    }
  }

  public List<String> errors() {
    return List.copyOf(errors);
  }

  public Context copy() {
    return new Context(options, comparator);
  }

}
