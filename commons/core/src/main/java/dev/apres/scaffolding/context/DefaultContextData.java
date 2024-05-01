package dev.apres.scaffolding.context;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.slf4j.MDC;

import dev.apres.scaffolding.property.Property;

public class DefaultContextData implements ContextData {

  private final Property prefix;
  private final Map<String, Object> data = Maps.newHashMap();
  private final Set<String> mdc = Sets.newHashSet();

  public DefaultContextData() {
    this((Property) null);
  }

  public DefaultContextData(@Nonnull String prefix) {
    this(new Property(prefix));
  }

  public DefaultContextData(@Nullable Property prefix) {
    super();
    this.prefix = prefix;
  }

  @SuppressWarnings("unchecked")
  @Nullable
  @Override
  public <T> T get(@Nonnull String key) {
    return (T) data.get(key);
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public <C extends ContextData> C getOrCreate(@Nonnull String key, @Nonnull Supplier<C> supplier) {
    return (C) data.computeIfAbsent(key, k -> supplier.get().copy(prefix(key)));
  }

  @Override
  public StringContextValue set(@Nonnull String key, @Nonnull String value) {
    data.put(key, value);
    return () -> addToMdc(key, value);
  }

  @Override
  public void set(@Nonnull String key, @Nonnull Number value) {
    data.put(key, value);
  }

  @Override
  public void set(@Nonnull String key, boolean value) {
    data.put(key, value);
  }

  @Override
  public void set(@Nonnull String key, @Nonnull Iterable<String> value) {
    data.put(key, ImmutableList.copyOf(value));
  }

  @Override
  public void remove(@Nonnull String key) {
    data.remove(key);
  }

  @Override
  public void clear() {
    data.clear();
  }

  @Override
  public ContextData copy() {
    return copy(prefix);
  }

  @Override
  public ContextData copy(Property prefix) {
    DefaultContextData copy = newInstance(prefix);
    for (Entry<String, Object> entry : data.entrySet()) {
      String key = entry.getKey();
      copy.data.put(key, copy(key, entry.getValue()));
    }
    copy.mdc.addAll(mdc);
    return copy;
  }

  @Override
  public ContextData restore() {
    ContextData copy = copy();
    mdc.forEach(key -> MDC.put(key, get(key)));
    return copy;
  }

  @Override
  public final int hashCode() {
    return Objects.hash(prefix, data, mdc);
  }

  @Override
  public final boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj instanceof DefaultContextData) {
      DefaultContextData that = (DefaultContextData) obj;
      return Objects.equals(prefix, that.prefix) && Objects.equals(data, that.data) && Objects.equals(mdc, that.mdc);
    }
    return false;
  }

  @Override
  public String toString() {
    return getClass().getSimpleName()
           + "{"
           + "prefix=" + prefix
           + ", data=" + data
           + ", mdc=" + mdc
           + '}';
  }

  protected DefaultContextData newInstance(Property prefix) {
    return new DefaultContextData(prefix);
  }

  private void addToMdc(String key, String value) {
    mdc.add(key);
    MDC.put(prefix(key).toString(), value);
  }

  private Property prefix(String key) {
    return prefix == null ? new Property(key) : prefix.nest(key);
  }

  private Object copy(String key, Object value) {
    if (value instanceof ContextData data) {
      return data.copy(prefix(key));
    }
    return value;
  }

}
