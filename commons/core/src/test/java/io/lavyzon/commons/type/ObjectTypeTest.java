package io.lavyzon.commons.type;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.test.BaseTest;
import io.lavyzon.commons.test.TestModelObject;

class ObjectTypeTest extends BaseTest implements TestModelObject<ObjectType> {

  @Override
  public InstanceWrapper<ObjectType> instances() {
    return new InstanceWrapper<>(
        () -> new ObjectType(MyObject.class),
        new ObjectType(Object.class)
    );
  }

  @Test
  void testName() throws Exception {
    Truth.assertThat(instances().instance1().name()).isEqualTo("io.lavyzon.commons.type.ObjectTypeTest$MyObject");
  }

  @Test
  void testJavaType() throws Exception {
    Truth.assertThat(instances().instance1().javaType()).isEqualTo(MyObject.class);
  }

  @Test
  void testConvert() throws Exception {
    Object obj = new MyObject();
    Truth.assertThat(ObjectType.OBJECT_TYPE.convert(obj)).hasValue(obj);
  }

  private static class MyObject {}

}
