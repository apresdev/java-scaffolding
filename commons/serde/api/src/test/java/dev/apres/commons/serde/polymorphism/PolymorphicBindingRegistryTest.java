package dev.apres.scaffolding.serde.polymorphism;

import java.util.Optional;
import java.util.Set;

import com.google.common.collect.ImmutableSet;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.model.ModelNamingResolver;
import dev.apres.scaffolding.test.BaseTest;

class PolymorphicBindingRegistryTest extends BaseTest {

  @Mock
  private ModelNamingResolver resolver1;
  @Mock
  private ModelNamingResolver resolver2;
  private PolymorphicBindingRegistry registry;

  @BeforeEach
  void beforeEach() throws Exception {
    when(resolver1.modelImplementation(TypeA.class)).thenReturn(Optional.of(TypeAImpl.class));
    when(resolver2.modelImplementation(TypeZ.class)).thenReturn(Optional.of(TypeZImpl.class));
    registry = new PolymorphicBindingRegistry(
        Set.of(
            PolymorphicBinding.of("typeA", Inf1.class, TypeA.class),
            PolymorphicBinding.of("typeB", Inf1.class, TypeB.class),
            PolymorphicBinding.of("typeZ", Inf2.class, TypeZ.class)
        ),
        Set.of(resolver1, resolver2)
    );
  }

  @Test
  void testTypeIdentifier() throws Exception {
    Truth.assertThat(registry.typeIdentifier(TypeA.class)).hasValue("typeA");
    Truth.assertThat(registry.typeIdentifier(TypeB.class)).hasValue("typeB");
    Truth.assertThat(registry.typeIdentifier(TypeZ.class)).hasValue("typeZ");
  }

  @Test
  void testTypeIdentifierForResolvedImplementation() throws Exception {
    Truth.assertThat(registry.typeIdentifier(TypeAImpl.class)).hasValue("typeA");
    Truth.assertThat(registry.typeIdentifier(TypeZImpl.class)).hasValue("typeZ");
  }

  @Test
  void testMissingTypeIdentifier() throws Exception {
    Truth.assertThat(registry.typeIdentifier(Object.class)).isEmpty();
  }

  @Test
  void testImplementation() throws Exception {
    Truth.assertThat(registry.implementation(Inf1.class, "typeA")).hasValue(TypeA.class);
    Truth.assertThat(registry.implementation(Inf1.class, "typeB")).hasValue(TypeB.class);
    Truth.assertThat(registry.implementation(Inf2.class, "typeZ")).hasValue(TypeZ.class);
  }

  @Test
  void testMissingImplementation() throws Exception {
    Truth.assertThat(registry.implementation(Inf1.class, "missing")).isEmpty();
  }

  @Test
  void testDifferentNamesForImplementation() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> new PolymorphicBindingRegistry(
        ImmutableSet.of(
            PolymorphicBinding.of("typeA", Inf1.class, TypeA.class),
            PolymorphicBinding.of("typeB", Inf1.class, TypeA.class)
        ),
        Set.of()
    ));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Type identifier for class dev.apres.scaffolding.serde.polymorphism.PolymorphicBindingRegistryTest$TypeA "
                   + "is already registered as 'typeA', can't change to 'typeB'");
  }

  @Test
  void testDuplicateTypeIdentifiers() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> new PolymorphicBindingRegistry(
        ImmutableSet.of(
            PolymorphicBinding.of("typeA", Inf1.class, TypeA.class),
            PolymorphicBinding.of("typeA", Inf1.class, TypeB.class)
        ),
        Set.of(resolver1, resolver2)
    ));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Implementation for type identifier 'typeA' already registered as "
                   + "class dev.apres.scaffolding.serde.polymorphism.PolymorphicBindingRegistryTest$TypeA, "
                   + "can't change to class dev.apres.scaffolding.serde.polymorphism.PolymorphicBindingRegistryTest$TypeB");
  }

  private interface Inf1 {}

  private interface Inf2 {}

  private static class TypeA implements Inf1 {}

  private static class TypeB implements Inf1 {}

  private static class TypeZ implements Inf2 {}

  // CHECKSTYLE.OFF: AbbreviationAsWordInName

  private static class TypeAImpl extends TypeA {}

  private static class TypeZImpl extends TypeZ {}
  // CHECKSTYLE.OFF: AbbreviationAsWordInName

}
