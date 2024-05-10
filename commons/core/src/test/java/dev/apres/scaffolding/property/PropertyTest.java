package dev.apres.scaffolding.property;

import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class PropertyTest extends BaseTest implements TestModelObject<Property> {

  @Override
  public InstanceWrapper<Property> instances() {
    return new InstanceWrapper<>(
        () -> new Property("key"),
        new Property("nested.key")
    );
  }

  @Override
  public String[] equalsIgnoredFields() {
    return new String[] { "parts" };
  }

  @Test
  void testTopLevel() throws Exception {
    Property property = new Property("key");
    Truth.assertThat(property.name()).isEqualTo("key");
    Truth.assertThat(property.topLevelName()).isEqualTo("key");
    Truth.assertThat(property.isTopLevel()).isTrue();
    Truth.assertThat(property.child()).isNull();
  }

  @Test
  void testNested() throws Exception {
    Property property = new Property("nested.key");
    Truth.assertThat(property.name()).isEqualTo("nested.key");
    Truth.assertThat(property.topLevelName()).isEqualTo("nested");
    Truth.assertThat(property.isTopLevel()).isFalse();

    Property child = property.child();
    Truth.assertThat(child).isEqualTo(new Property("key"));
    Truth.assertThat(child.name()).isEqualTo("key");
    Truth.assertThat(child.topLevelName()).isEqualTo("key");
    Truth.assertThat(child.isTopLevel()).isTrue();
  }

  @Test
  void testDeeplyNested() throws Exception {
    Property property = new Property("1.2.3.4.5");
    Truth.assertThat(property.name()).isEqualTo("1.2.3.4.5");
    Truth.assertThat(property.topLevelName()).isEqualTo("1");
    Truth.assertThat(property.isTopLevel()).isFalse();

    Property child = property.child();
    Truth.assertThat(child).isEqualTo(new Property("2.3.4.5"));
    Truth.assertThat(child.name()).isEqualTo("2.3.4.5");
    Truth.assertThat(child.topLevelName()).isEqualTo("2");
    Truth.assertThat(child.isTopLevel()).isFalse();

    child = child.child();
    Truth.assertThat(child).isEqualTo(new Property("3.4.5"));
    Truth.assertThat(child.name()).isEqualTo("3.4.5");
    Truth.assertThat(child.topLevelName()).isEqualTo("3");
    Truth.assertThat(child.isTopLevel()).isFalse();

    child = child.child();
    Truth.assertThat(child).isEqualTo(new Property("4.5"));
    Truth.assertThat(child.name()).isEqualTo("4.5");
    Truth.assertThat(child.topLevelName()).isEqualTo("4");
    Truth.assertThat(child.isTopLevel()).isFalse();

    child = child.child();
    Truth.assertThat(child).isEqualTo(new Property("5"));
    Truth.assertThat(child.name()).isEqualTo("5");
    Truth.assertThat(child.topLevelName()).isEqualTo("5");
    Truth.assertThat(child.isTopLevel()).isTrue();
  }

  @Test
  void testFromParts() throws Exception {
    Property property = new Property(List.of("1", "2", "3"));
    Truth.assertThat(property.name()).isEqualTo("1.2.3");
    Truth.assertThat(property.topLevelName()).isEqualTo("1");
    Truth.assertThat(property.isTopLevel()).isFalse();

    Property child = property.child();
    Truth.assertThat(child).isEqualTo(new Property("2.3"));
    Truth.assertThat(child.name()).isEqualTo("2.3");
    Truth.assertThat(child.topLevelName()).isEqualTo("2");
    Truth.assertThat(child.isTopLevel()).isFalse();

    child = child.child();
    Truth.assertThat(child).isEqualTo(new Property("3"));
    Truth.assertThat(child.name()).isEqualTo("3");
    Truth.assertThat(child.topLevelName()).isEqualTo("3");
    Truth.assertThat(child.isTopLevel()).isTrue();
  }

  @Test
  void testCustomSeparator() throws Exception {
    Property property = new Property("1/2/3", '/');
    Truth.assertThat(property.name()).isEqualTo("1/2/3");
    Truth.assertThat(property.topLevelName()).isEqualTo("1");
    Truth.assertThat(property.isTopLevel()).isFalse();

    Property child = property.child();
    Truth.assertThat(child).isEqualTo(new Property("2/3", '/'));
    Truth.assertThat(child.name()).isEqualTo("2/3");
    Truth.assertThat(child.topLevelName()).isEqualTo("2");
    Truth.assertThat(child.isTopLevel()).isFalse();

    child = child.child();
    Truth.assertThat(child).isEqualTo(new Property("3", '/'));
    Truth.assertThat(child.name()).isEqualTo("3");
    Truth.assertThat(child.topLevelName()).isEqualTo("3");
    Truth.assertThat(child.isTopLevel()).isTrue();
  }

  @Test
  void testNest() throws Exception {
    Truth.assertThat(new Property("parent").nest("child").name()).isEqualTo("parent.child");
  }

  @Test
  void testNestNestedProperty() throws Exception {
    Property property = new Property("parent").nest("child.grandchild");
    Truth.assertThat(property.name()).isEqualTo("parent.child.grandchild");
    Truth.assertThat(property.child().name()).isEqualTo("child.grandchild");
    Truth.assertThat(property.child().child().name()).isEqualTo("grandchild");
  }

  @Test
  void testParent() throws Exception {
    Property property = new Property("deeply.nested.key");
    Property parent = property.parent();
    Truth.assertThat(parent.name()).isEqualTo("deeply.nested");
    parent = parent.parent();
    Truth.assertThat(parent.name()).isEqualTo("deeply");
    Truth.assertThat(parent.parent()).isNull();
  }

}
