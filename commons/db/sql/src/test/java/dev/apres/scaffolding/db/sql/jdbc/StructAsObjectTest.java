package dev.apres.scaffolding.db.sql.jdbc;

import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;
import dev.apres.scaffolding.type.ObjectType;
import dev.apres.scaffolding.type.SimpleType;
import dev.apres.scaffolding.type.StructType;
import dev.apres.scaffolding.type.StructType.Attribute;

class StructAsObjectTest extends BaseTest implements TestModelObject<StructAsObject> {

  @Override
  public InstanceWrapper<StructAsObject> instances() {
    StructType structType = new StructType(new Attribute("a", SimpleType.STRING), new Attribute("b", SimpleType.BOOLEAN));
    return new InstanceWrapper<>(
        () -> new StructAsObject(structType, new ObjectType(MyPojo.class)),
        new StructAsObject(structType, new ObjectType(Map.class))
    );
  }

  @Test
  void testName() throws Exception {
    Truth.assertThat(instances().instance1().name()).isEqualTo("dev.apres.scaffolding.db.sql.jdbc.StructAsObjectTest$MyPojo");
  }

  @Test
  void testJavaType() throws Exception {
    Truth.assertThat(instances().instance1().javaType()).isEqualTo(MyPojo.class);
  }

  @Test
  void testRawType() throws Exception {
    StructAsObject type = instances().instance1();
    Truth.assertThat(type.rawType(new MyPojo("a", true), List.of(type.object(), SimpleType.STRING))).isEqualTo(type.object());
  }

  @Test
  void testConvert() throws Exception {
    MyPojo pojo = new MyPojo("a", true);
    Truth.assertThat(instances().instance1().convert(pojo)).hasValue(pojo);
  }

  private record MyPojo(String a, boolean b) {}

}
