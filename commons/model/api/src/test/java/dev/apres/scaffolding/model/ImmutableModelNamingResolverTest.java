package dev.apres.scaffolding.model;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.MyImmutable.MyInnerImmutable;
import dev.apres.scaffolding.test.BaseTest;

@SuppressWarnings("PMD.ClassNamingConventions")
class ImmutableModelNamingResolverTest extends BaseTest {

  private ImmutableModelNamingResolver resolver;

  @BeforeEach
  void beforeEach() throws Exception {
    resolver = new ImmutableModelNamingResolver();
  }

  @Test
  void testIsModelTypeBaseClass() throws Exception {
    Truth.assertThat(resolver.canBeModelType(MyImmutable.class)).isTrue();
  }

  @Test
  void testIsModelTypeImplementation() throws Exception {
    Truth.assertThat(resolver.canBeModelType(_MyImmutable.class)).isTrue();
  }

  @Test
  void testIsModelTypeInnerImplementation() throws Exception {
    Truth.assertThat(resolver.canBeModelType(_MyInnerImmutable.class)).isTrue();
  }

  @Test
  void testIsModelTypeNotImmutable() throws Exception {
    Truth.assertThat(resolver.canBeModelType(Object.class)).isTrue();
  }

  @Test
  void testModelImplementation() throws Exception {
    Truth.assertThat(resolver.modelImplementation(MyImmutable.class)).hasValue(_MyImmutable.class);
  }

  @Test
  void testModelInnerImplementation() throws Exception {
    Truth.assertThat(resolver.modelImplementation(MyInnerImmutable.class)).hasValue(_MyInnerImmutable.class);
  }

  @Test
  void testModelImplementationNotImmutable() throws Exception {
    Truth.assertThat(resolver.modelImplementation(Object.class)).isEmpty();
  }

  @Test
  void testGeneratedModelImplementation() throws Exception {
    Truth.assertThat(resolver.modelImplementation(_MyGeneratedModel_WithSuffix.class)).hasValue(_MyGeneratedModel.class);
  }

  @Test
  void testModelBaseClass() throws Exception {
    Truth.assertThat(resolver.modelBaseClass(_MyImmutable.class)).hasValue(MyImmutable.class);
  }

  @Test
  void testModelInnerBaseClass() throws Exception {
    Truth.assertThat(resolver.modelBaseClass(_MyInnerImmutable.class)).hasValue(MyInnerImmutable.class);
  }

  @Test
  void testModelBaseClassNotImmutable() throws Exception {
    Truth.assertThat(resolver.modelBaseClass(_MyModelObject.class)).isEmpty();
  }

  @Test
  void testModelBaseClassNoSuperClass() throws Exception {
    Truth.assertThat(resolver.modelBaseClass(_MyContract.class)).isEmpty();
  }

  @Test
  void testModelBaseClassObjectSuperClass() throws Exception {
    Truth.assertThat(resolver.modelBaseClass(_MyOtherModelObject.class)).isEmpty();
  }

  @Test
  void testModelBaseClassObjectSubClass() throws Exception {
    Truth.assertThat(resolver.modelBaseClass(_MySubModelObject.class)).isEmpty();
  }

  @Test
  void testModelBaseClassWithIntermediateClass() throws Exception {
    Truth.assertThat(resolver.modelBaseClass(_MyModel.class)).hasValue(MyModel.class);
  }

  // CHECKSTYLE.OFF: TypeName
  /* default */ interface _MyGeneratedModel_WithSuffix {}

  private interface MyModel {}

  private interface _MyContract {}

  private static class _MyModelObject implements _MyContract {}

  private static class _MyOtherModelObject {}

  private static class _MySubModelObject extends _MyModelObject {}

  private static class _MyModel_Intermediate implements MyModel {}

  private static class _MyModel extends _MyModel_Intermediate {}
  // CHECKSTYLE.ON: TypeName

}
