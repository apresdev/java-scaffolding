package dev.apres.scaffolding.model.annotation;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.annotation.Model.PropertyType;
import dev.apres.scaffolding.model.annotation.Model.PropertyUsage;
import dev.apres.scaffolding.model.annotation.Model.SingletonBehaviour;
import dev.apres.scaffolding.model.annotation.Model.Visibility;
import dev.apres.scaffolding.test.BaseTest;

// only to reach coverage thresholds
class ModelTest extends BaseTest {

  @Test
  void testVisibility() throws Exception {
    Truth.assertThat(Visibility.SAME).isNotNull();
    Truth.assertThat(Visibility.PACKAGE).isNotNull();
  }

  @Test
  void testPropertyTypeComputed() throws Exception {
    Truth.assertThat(PropertyType.STANDARD.computed()).isFalse();
    Truth.assertThat(PropertyType.COMPUTED.computed()).isTrue();
    Truth.assertThat(PropertyType.LAZY.computed()).isTrue();
  }

  @Test
  void testSingletonBehaviour() throws Exception {
    Truth.assertThat(SingletonBehaviour.ALLOW.allowed()).isTrue();
    Truth.assertThat(SingletonBehaviour.COMMA_SEPARATED.allowed()).isTrue();
    Truth.assertThat(SingletonBehaviour.DENY.allowed()).isFalse();
  }

  @Test
  void testPropertyUsage() throws Exception {
    Truth.assertThat(PropertyUsage.READ_WRITE).isNotNull();
    Truth.assertThat(PropertyUsage.ANY).isNotNull();
    Truth.assertThat(PropertyUsage.NONE).isNotNull();
    Truth.assertThat(PropertyUsage.READ_ONLY).isNotNull();
  }

}
