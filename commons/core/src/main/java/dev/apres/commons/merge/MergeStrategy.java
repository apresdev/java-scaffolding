package dev.apres.scaffolding.merge;

import javax.annotation.Nullable;

@FunctionalInterface
public interface MergeStrategy {

  /**
   * Merges the {@code override} value into the {@code base} object.
   */
  @Nullable
  Object merge(@Nullable Object base, @Nullable Object override);

  /**
   * {@link MergeStrategy} that uses the {@code override value}, unless both objects are {@link java.util.Map}, in which case each value in the map
   * with the same key are merged.
   */
  static MergeStrategy override() {
    return OverrideMergeStrategy.INSTANCE;
  }

  /**
   * {@link MergeStrategy} that merges {@link java.util.Map}s and {@link Iterable}s using control keys provided by the user to impact the merge
   * behaviour.
   *
   * <p>see the README for more details.
   */
  static MergeStrategy append() {
    return AppendMergeStrategy.INSTANCE;
  }

}
