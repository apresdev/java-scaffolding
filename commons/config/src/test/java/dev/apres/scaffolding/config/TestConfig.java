package dev.apres.scaffolding.config;

import com.google.re2j.Pattern;
import nl.jqno.equalsverifier.api.SingleTypeEqualsVerifierApi;

import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.serde.jackson.yaml.TestYamlSerializable;
import dev.apres.scaffolding.unit.DurationUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

public interface TestConfig<T> extends TestGeneratedModelObject<T>, TestYamlSerializable<T> {

  @Override
  default String[] equalsIgnoredFields() {
    return new String[] { "publisher" };
  }

  @Override
  default SingleTypeEqualsVerifierApi<T> equalsVerifier() {
    return TestGeneratedModelObject.super.equalsVerifier()
        .withPrefabValues(
            UnitQuantity.class,
            new UnitQuantity<>(12, DurationUnit.SECOND),
            new UnitQuantity<>(32, DurationUnit.NANO)
        )
        .withPrefabValues(
            Pattern.class,
            Pattern.compile("[a-z]+"),
            Pattern.compile(".*")
        );
  }

}
