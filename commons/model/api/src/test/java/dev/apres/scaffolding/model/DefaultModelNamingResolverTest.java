package dev.apres.scaffolding.model;

import java.util.Optional;
import java.util.Set;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.test.BaseTest;

class DefaultModelNamingResolverTest extends BaseTest {

  @Mock
  private ModelNamingResolver resolver1;
  @Mock
  private ModelNamingResolver resolver2;

  private DefaultModelNamingResolver resolver;

  @BeforeEach
  void beforeEach() throws Exception {
    resolver = new DefaultModelNamingResolver(Set.of(resolver1, resolver2));
  }

  @Test
  void testCanBeModelType() throws Exception {
    when(resolver1.canBeModelType(Object.class)).thenReturn(false);
    when(resolver2.canBeModelType(Object.class)).thenReturn(true);
    Truth.assertThat(resolver.canBeModelType(Object.class)).isTrue();
  }

  @Test
  void testCanBeModelTypeMatchNone() throws Exception {
    when(resolver1.canBeModelType(Object.class)).thenReturn(false);
    when(resolver2.canBeModelType(Object.class)).thenReturn(false);
    Truth.assertThat(resolver.canBeModelType(Object.class)).isFalse();
  }

  @Test
  void testModelImplementation() throws Exception {
    when(resolver1.modelImplementation(Object.class)).thenReturn(Optional.empty());
    when(resolver2.modelImplementation(Object.class)).thenReturn(Optional.of(String.class));
    Truth.assertThat(resolver.modelImplementation(Object.class)).hasValue(String.class);
  }

  @Test
  void testModelImplementationMatchNone() throws Exception {
    when(resolver1.modelImplementation(Object.class)).thenReturn(Optional.empty());
    when(resolver2.modelImplementation(Object.class)).thenReturn(Optional.empty());
    Truth.assertThat(resolver.modelImplementation(Object.class)).isEmpty();
  }

  @Test
  void testModelBaseClass() throws Exception {
    when(resolver1.modelBaseClass(Object.class)).thenReturn(Optional.empty());
    when(resolver2.modelBaseClass(Object.class)).thenReturn(Optional.of(String.class));
    Truth.assertThat(resolver.modelBaseClass(Object.class)).hasValue(String.class);
  }

  @Test
  void testModelBaseClassMatchNone() throws Exception {
    when(resolver1.modelBaseClass(Object.class)).thenReturn(Optional.empty());
    when(resolver2.modelBaseClass(Object.class)).thenReturn(Optional.empty());
    Truth.assertThat(resolver.modelBaseClass(Object.class)).isEmpty();
  }

}
