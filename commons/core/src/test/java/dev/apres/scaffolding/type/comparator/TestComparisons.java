package dev.apres.scaffolding.type.comparator;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;
import com.google.common.truth.Truth;

import dev.apres.scaffolding.flags.EnumFlags;

public interface TestComparisons {

  static void assertEqual(Object value, Object expected) {
    assertEqual(new Context(EnumFlags.of(Context.Option.COLLECT_ERRORS)), value, expected);
  }

  static void assertEqual(Context context, Object value, Object expected) {
    int res = TypedValueComparator.INSTANCE.compare(value, expected, context);
    Truth.assertWithMessage("Comparison errors:" + Joiner.on("\n - ")
            .join(ImmutableList.<String>builder()
                      .add("")
                      .addAll(context.errors())
                      .build()))
        .that(res)
        .isEqualTo(0);
  }

}
