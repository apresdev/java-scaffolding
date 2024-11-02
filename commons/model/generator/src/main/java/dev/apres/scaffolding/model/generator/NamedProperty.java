package dev.apres.scaffolding.model.generator;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.squareup.javapoet.TypeName;
import org.apache.commons.lang3.StringUtils;

import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyUsage;

// wrapper around a property that can be accessed by its name for implementation of PropertyBasedObject
/* default */ class NamedProperty {

  // the name of the java method representing the property
  private final String javaName;
  // the name of the property
  private final String name;
  // the aliases of the property (singular form and any other aliases defined)
  private final Set<String> aliases;
  // all the names the property can be referred to as (its name and aliases)
  private final Set<String> names;
  // the java name with first letter capitalized to build with* methods
  private final String capitalizedName;
  // the type of the property as Immutables will expect it in with* methods
  private final TypeName type;
  // usage of the property through the PropertyBasedObject APIs
  private final PropertyUsage usage;
  // whether the property is computed (then it can't be set)
  private final boolean computed;

  /* default */ NamedProperty(GeneratedModelMethod property) {
    super();
    ProcessedModelProperty processed = property.processed();
    this.javaName = processed.javaName();
    this.name = processed.name();
    Property annotation = processed.annotation();
    List<String> aliasesBuilder = Lists.newArrayList();
    if (annotation == null) {
      this.usage = PropertyUsage.READ_WRITE;
      this.computed = property.check();
    } else {
      this.usage = annotation.usage();
      this.computed = annotation.type().computed();
      if (usage != PropertyUsage.ANY) {
        String singular = annotation.singular();
        if (!singular.isBlank()) {
          aliasesBuilder.add(singular);
        }
        aliasesBuilder.addAll(Arrays.asList(annotation.alias()));
      }
    }
    if (usage != PropertyUsage.ANY) {
      // we don't need to access properties with the 'any' flag by their name, only keys within it
      aliasesBuilder.add(javaName);
    }
    // always remove the property name from the aliases
    // it avoids having to later de-duplicate to avoid adding twice the same string (it goes in a set anyway, so there won't be any duplicates, but
    // it doesn't look good in the generated code to have .add("myName").add("myName") ...
    aliasesBuilder.remove(name);

    aliases = ImmutableSet.copyOf(aliasesBuilder);
    names = ImmutableSet.<String>builder()
        .add(name)
        .addAll(aliases)
        .build();

    this.capitalizedName = StringUtils.capitalize(javaName);
    this.type = property.parameterizedTypes().buildImmutableType(processed.method().getReturnType());
  }

  /* default */ String javaName() {
    return javaName;
  }

  /* default */ String name() {
    return name;
  }

  /* default */ Set<String> names() {
    return names;
  }

  /* default */ Set<String> aliases() {
    return aliases;
  }

  /* default */ String capitalizedName() {
    return capitalizedName;
  }

  /* default */ TypeName type() {
    return type;
  }

  /* default */ Optional<TypeName> boxedType() {
    if (type.isPrimitive()) {
      return Optional.of(type.box());
    }
    return Optional.empty();
  }

  /* default */ boolean allowAccessByName() {
    return usage != PropertyUsage.NONE;
  }

  /* default */ boolean readOnly() {
    return computed || usage == PropertyUsage.READ_ONLY;
  }

  /* default */ boolean any() {
    return usage == PropertyUsage.ANY;
  }

}
