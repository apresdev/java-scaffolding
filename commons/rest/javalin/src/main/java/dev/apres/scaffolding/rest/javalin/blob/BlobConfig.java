package dev.apres.scaffolding.rest.javalin.blob;

import java.util.Set;
import javax.annotation.Nonnull;

import com.google.common.net.MediaType;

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

  @Property(type = PropertyType.COMPUTED)
  @Nonnull
  default Set<MediaType> mediaTypes() {
    return Loop.map(contentTypes(), MediaType::parse, EnumFlags.of(IterableOption.SET));
  }

  @Property(type = PropertyType.COMPUTED)
  default long maxLengthInBytes() {
    return maxLength().convertTo(ByteUnit.BYTE).longValueExact();
  }

}
