package dev.apres.scaffolding.model.test;

import java.lang.reflect.Modifier;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.model.test.MyParameterizedModel.MyListOfParameterizedModels;
import dev.apres.scaffolding.model.test.MySecrets.MySecret;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.TypeWrapper;

class MyModelTest extends BaseTest implements TestGeneratedModelObject<MyModel>, BaseMyModelTest {

  @Override
  public InstanceWrapper<MyModel> instances() {
    return new InstanceWrapper<>(
        () -> _MyModel.builder()
            ._string("string1")
            ._boolean(true)
            ._char('c')
            ._byte((byte) 0x00)
            ._short((short) 1)
            ._int(2)
            ._long(3L)
            ._float(0.4f)
            ._double(0.5)
            .add_list("a", "b")
            .add_set("c", "d", "c")
            .put_map("k1", "v1")
            .put_map("k2", "v2")
            .addMan("John")
            .addWoman("Jane")
            .putPerson("John", "m")
            .putPerson("Jane", "w")
            .str("value")
            .addChild("Peter")
            .build(),
        _MyModel.builder()
            ._string("string2")
            ._boolean(false)
            ._char('x')
            ._byte((byte) 0xff)
            ._short(Short.MAX_VALUE)
            ._int(Integer.MAX_VALUE)
            ._long(Long.MAX_VALUE)
            ._float(Float.MAX_VALUE)
            ._double(Double.MAX_VALUE)
            .build()
    );
  }

  @Test
  void testVisibility() throws Exception {
    assertNonVisible(_MyPrivateModel_Model.class);
    assertNonVisible(_MyPrivateModel.class);
    assertNonVisible(_MyPrivateModel.Builder.class);

    Truth.assertThat(Modifier.isPublic(_MyModel_Model.class.getModifiers())).isTrue();
    Truth.assertThat(Modifier.isPublic(_MyModel.class.getModifiers())).isTrue();
  }

  @Test
  void testSecret() throws Exception {
    Truth.assertThat(_MySecret.builder()
                         .str("str")
                         .secret("secret1")
                         .build()
                         .toString()).isEqualTo("MySecret{secret=***, str=str}");
    Truth.assertThat(_MyCustomSecret.builder()
                         .str("str")
                         .secret("secret1")
                         .build()
                         .toString()).isEqualTo("MyCustomSecret{secret=<redacted>, str=str}");
  }

  @Test
  void testCustomEqualsHashCodeToString() throws Exception {
    MyCustomModel obj1 = _MyCustomModel.builder().str("str1").num(1).build();
    MyCustomModel obj2 = _MyCustomModel.builder().str("str1").num(1).build();
    MyCustomModel obj3 = _MyCustomModel.builder().str("str1").num(2).build();
    MyCustomModel obj4 = _MyCustomModel.builder().str("str2").num(1).build();
    MyCustomModel obj5 = _MyCustomModel.builder().str("str2").num(2).build();

    Truth.assertThat(obj1.toString()).isEqualTo("str1");
    Truth.assertThat(obj4.toString()).isEqualTo("str2");

    Truth.assertThat(obj1).isNotEqualTo(null);
    Truth.assertThat(obj1).isNotEqualTo(new Object());
    Truth.assertThat(obj1).isEqualTo(obj2);
    Truth.assertThat(obj1).isEqualTo(obj3);
    Truth.assertThat(obj1).isNotEqualTo(obj4);
    Truth.assertThat(obj1).isNotEqualTo(obj5);

    Truth.assertThat(obj4).isEqualTo(obj5);

    Truth.assertThat(obj1.hashCode()).isEqualTo("str1".hashCode());
    Truth.assertThat(obj4.hashCode()).isEqualTo("str2".hashCode());
  }

  @Test
  void testComputed() throws Exception {
    Truth.assertThat(instances().instance1().computed()).isEqualTo("John=m,Jane=w");
  }

  @Test
  void testLazy() throws Exception {
    Truth.assertThat(instances().instance1().lazy()).containsExactly("John", "Jane");
  }

  @Test
  void testIgnored() throws Exception {
    MyModel instance = instances().instance1();
    Truth.assertThat(instance.doIt()).isEqualTo("done");
    Assertions.assertThrows(NoSuchMethodException.class, () -> instance.getClass().getDeclaredMethod("doIt"));
  }

  @Test
  void testTransient() throws Exception {
    MyTransientModel obj1 = _MyTransientModel.builder().str("str1").transientProperty("v1").build();
    MyTransientModel obj2 = _MyTransientModel.builder().str("str1").transientProperty("v2").build();
    MyTransientModel obj3 = _MyTransientModel.builder().str("str2").transientProperty("v1").build();

    Truth.assertThat(obj1.toString()).isEqualTo("MyTransientModel{str=str1}");
    Truth.assertThat(obj3.toString()).isEqualTo("MyTransientModel{str=str2}");

    Truth.assertThat(obj1).isEqualTo(obj2);
    Truth.assertThat(obj1).isNotEqualTo(obj3);

    Truth.assertThat(obj1.hashCode()).isEqualTo(obj2.hashCode());
  }

  @Test
  void testParameterized() throws Exception {
    Truth.assertThat(_MyParameterizedModel.builder()
                         .addChild(_MyPrivateModel.builder().str("v1").build())
                         .addChild(_MySecret.builder().str("v2").secret("pwd").build())
                         .build()
                         .toString())
        .isEqualTo("MyParameterizedModel{children=[MyPrivateModel{str=v1}, MySecret{secret=***, str=v2}]}");
  }

  @Test
  void testJackson() throws Exception {
    Serde serde = serde();
    MyModel instance = instances().instance1();
    String yaml = serde.serialize(instance, SerializationContext.of().withPretty(true)).asString();
    Truth.assertThat(yaml)
        .isEqualTo(
            """
            ---
            men:
            - John
            women:
            - Jane
            people:
              John: m
              Jane: w
            str: value
            children:
            - Peter
            _string: string1
            _boolean: true
            _char: c
            _byte: 0
            _short: 1
            _int: 2
            _long: 3
            _float: 0.4
            _double: 0.5
            _list:
            - a
            - b
            _set:
            - c
            - d
            _map:
              k1: v1
              k2: v2
            """
        );
    MyModel deserialized = serde.deserialize(new StringSerializedInput(yaml), MyModel.class);
    Truth.assertThat(deserialized).isEqualTo(instance);
  }

  @Test
  void testSingletonDeserializer() throws Exception {
    String yaml = """
                  _string: string1
                  _boolean: true
                  _char: c
                  _byte: 0
                  _short: 1
                  _int: 2
                  _long: 3
                  _float: 0.4
                  _double: 0.5
                  woman: Jane
                  man: John
                  child: Peter, Brian
                  """;
    MyModel model = serde().deserialize(new StringSerializedInput(yaml), MyModel.class);
    Truth.assertThat(model)
        .isEqualTo(_MyModel.builder()
                       ._string("string1")
                       ._boolean(true)
                       ._char('c')
                       ._byte((byte) 0x00)
                       ._short((short) 1)
                       ._int(2)
                       ._long(3L)
                       ._float(0.4f)
                       ._double(0.5)
                       .addMan("John")
                       .addWoman("Jane")
                       .addChild("Peter")
                       .addChild("Brian")
                       .build());
  }

  @Test
  void testParameterizedSingletonDeserializer() throws Exception {
    String yaml = """
                  children:
                    - str: child1
                      secret: secret1
                    - str: child2
                      secret: secret2
                  """;
    MyListOfParameterizedModels<MySecret> model = serde().deserialize(
        new StringSerializedInput(yaml),
        TypeWrapper.of(MyListOfParameterizedModels.class, MySecret.class)
    );
    Truth.assertThat(model)
        .isEqualTo(_MyListOfParameterizedModels.builder()
                       .addChild(_MySecret
                                     .builder()
                                     .str("child1")
                                     .secret("secret1")
                                     .build())
                       .addChild(_MySecret
                                     .builder()
                                     .str("child2")
                                     .secret("secret2")
                                     .build())
                       .build());
  }

  private void assertNonVisible(Class<?> type) {
    int modifiers = type.getModifiers();
    Truth.assertThat(Modifier.isPublic(modifiers)).isFalse();
    Truth.assertThat(Modifier.isProtected(modifiers)).isFalse();
    Truth.assertThat(Modifier.isPrivate(modifiers)).isFalse();
  }

}
