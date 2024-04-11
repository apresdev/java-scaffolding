package dev.apres.scaffolding.model.annotation;

import nl.jqno.equalsverifier.Warning;
import nl.jqno.equalsverifier.api.SingleTypeEqualsVerifierApi;

import dev.apres.scaffolding.immutable.TestImmutable;

public interface TestGeneratedModelObject<T> extends TestImmutable<T> {

  @Override
  default SingleTypeEqualsVerifierApi<T> equalsVerifier() {
    return TestImmutable.super.equalsVerifier()
        .withCachedHashCode("hashCode", "computeHashCode", instances().instance1())
        // the hashCode field is transient in the generated Immutable class, EqualsVerifier will complain that a transient field is having an impact
        // on the hashCode result
        // ignore the field with .withIgnoredFields("hashCode") is unfortunately not enough, so need to fully suppress the check
        // doesn't ignore on its own the
        .suppress(Warning.TRANSIENT_FIELDS);
  }

}
