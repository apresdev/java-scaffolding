package dev.apres.scaffolding.type;

import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class ParameterizedObjectTypeTest extends BaseTest implements TestModelObject<ParameterizedObjectType> {

  @Override
  public InstanceWrapper<ParameterizedObjectType> instances() {
    return new InstanceWrapper<>(
        () -> new ParameterizedObjectType(MyParameterizedObject.class, List.of(SimpleType.STRING, SimpleType.NUMBER, SimpleType.BOOLEAN)),
        new ParameterizedObjectType(MyParameterizedObject.class, List.of(SimpleType.NUMBER, SimpleType.STRING, SimpleType.DATE_TIME))
    );
  }

  @Test
  void testName() throws Exception {
    Truth.assertThat(instances().instance1().name())
        .isEqualTo("dev.apres.scaffolding.type.ParameterizedObjectTypeTest$MyParameterizedObject<STRING, NUMBER, BOOLEAN>");
  }

  @Test
  void testJavaType() throws Exception {
    Truth.assertThat(instances().instance1().javaType()).isEqualTo(MyParameterizedObject.class);
  }

  @Test
  void testForArguments() throws Exception {
    Truth.assertThat(instances().instance1().forArguments(List.of(SimpleType.NUMBER, SimpleType.STRING, SimpleType.DATE_TIME)).arguments())
        .containsExactly(SimpleType.NUMBER, SimpleType.STRING, SimpleType.DATE_TIME);
  }

  private static class MyParameterizedObject<A, B, C> {}

}
