package dev.apres.scaffolding.rest.javalin.blob;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nonnull;

import com.google.common.net.MediaType;
import com.google.re2j.Pattern;

import dev.apres.scaffolding.config.common.InheritedConfig;
import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;
import dev.apres.scaffolding.unit.ByteUnit;
import dev.apres.scaffolding.unit.UnitQuantity;
import dev.apres.scaffolding.util.Loop;
import dev.apres.scaffolding.util.Loop.IterableOption;

@Model
public interface BlobConfig extends InheritedConfig<BlobConfig> {

  @Nonnull
  UnitQuantity<ByteUnit> maxLength();

  @Nonnull
  Set<String> contentTypes();

  @Nonnull
  String prefix();

  @Property(type = PropertyType.COMPUTED)
  @Nonnull
  default Set<MediaType> mediaTypes() {
    return Loop.map(contentTypes(), MediaType::parse, EnumFlags.of(IterableOption.SET));
  }

  @Property(type = PropertyType.COMPUTED)
  default long maxLengthInBytes() {
    return maxLength().convertTo(ByteUnit.BYTE).longValueExact();
  }

  @Property(type = PropertyType.COMPUTED)
  @Nonnull
  @SuppressWarnings("PMD.AvoidLiteralsInIfCondition")
  default String normalizedPrefix() {
    String normalized = prefix();
    if (normalized.charAt(0) == '/') {
      normalized = normalized.substring(1);
    }
    if (normalized.charAt(normalized.length() - 1) != '/') {
      normalized += '/';
    }
    return normalized;
  }

  @Property(type = PropertyType.LAZY)
  @Nonnull
  default Map<Pattern, BlobConfig> patternChildren() {
    return Loop.map(children(), Pattern::compile, Function.identity(), EnumFlags.empty());
  }

}
