package dev.apres.scaffolding.type.comparator;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

@FunctionalInterface
public interface ValueComparator {

  int compare(@Nullable Object value, @Nullable Object expected, @Nonnull Context context);

}
