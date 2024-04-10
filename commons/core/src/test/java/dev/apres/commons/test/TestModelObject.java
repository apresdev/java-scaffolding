package dev.apres.scaffolding.test;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.api.SingleTypeEqualsVerifierApi;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

/**
 * Tests to make sure that model objects properly implement {@link Object#equals(Object)}, {@link Object#hashCode()} and {@link Object#toString()}.
 *
 * <p>Implementing test should provide a list of instances that will be used to test the contract, wrapped in a {@link InstanceWrapper}.
 *
 * @param <T> the type of the model object under test
 */
public interface TestModelObject<T> extends TestHelper {

  String[] EMPTY_STRINGS = new String[0];

  String INSTANCE1 = "instance1";
  String INSTANCE2 = "instance2";
  String INSTANCE3 = "instance3";
  String OTHER_INSTANCE = "other instance";
  String MORE_INSTANCES = "additional instances";
  int ITERATIONS = 12;

  InstanceWrapper<T> instances();

  default boolean skipEqualsVerifier() {
    return false;
  }

  default String[] equalsIgnoredFields() {
    return EMPTY_STRINGS;
  }

  default SingleTypeEqualsVerifierApi<T> equalsVerifier() {
    @SuppressWarnings("unchecked") Class<T> type = (Class<T>) instances().instance1().getClass();
    return EqualsVerifier.forClass(type)
        .withIgnoredFields(equalsIgnoredFields());
  }

  @Test
  default void testEquals() throws Exception {
    if (!skipEqualsVerifier()) {
      equalsVerifier().verify();
    }
  }

  @Test
  default void testEqualsWithRandomObject() throws Exception {
    Object o = new Object();
    String newObj = "a new object";
    InstanceWrapper<T> instances = instances();
    assertNotEqual(INSTANCE1, newObj, instances.instance1(), o);
    assertNotEqual(INSTANCE2, newObj, instances.instance2(), o);
    assertNotEqual(INSTANCE3, newObj, instances.instance3(), o);
    assertNotEqual(OTHER_INSTANCE, newObj, instances.otherInstance(), o);
    for (T instance : instances.moreInstances()) {
      assertNotEqual(MORE_INSTANCES, newObj, instance, o);
    }
  }

  @Test
  default void testEqualsWithNull() throws Exception {
    String nullObj = "null";
    InstanceWrapper<T> instances = instances();
    assertNotEqual(INSTANCE1, nullObj, instances.instance1(), null);
    assertNotEqual(INSTANCE2, nullObj, instances.instance2(), null);
    assertNotEqual(INSTANCE3, nullObj, instances.instance3(), null);
    assertNotEqual(OTHER_INSTANCE, nullObj, instances.otherInstance(), null);
    for (T instance : instances.moreInstances()) {
      assertNotEqual(MORE_INSTANCES, nullObj, instance, null);
    }
  }

  @Test
  default void testEqualsWithDifferentInstance() throws Exception {
    InstanceWrapper<T> instances = instances();
    assertNotEqual(INSTANCE1, OTHER_INSTANCE, instances.instance1(), instances.otherInstance());
    assertNotEqual(INSTANCE2, OTHER_INSTANCE, instances.instance2(), instances.otherInstance());
    assertNotEqual(INSTANCE3, OTHER_INSTANCE, instances.instance3(), instances.otherInstance());

    for (T instance : instances.moreInstances()) {
      assertNotEqual(MORE_INSTANCES, INSTANCE1, instance, instances.instance1());
      assertNotEqual(MORE_INSTANCES, INSTANCE2, instance, instances.instance2());
      assertNotEqual(MORE_INSTANCES, INSTANCE3, instance, instances.instance3());
      assertNotEqual(MORE_INSTANCES, OTHER_INSTANCE, instance, instances.otherInstance());
    }
  }

  @Test
  default void testEqualsIsReflexive() throws Exception {
    InstanceWrapper<T> instances = instances();
    String reflexive = "equals should be reflexive for ";
    Truth.assertWithMessage(reflexive + INSTANCE1).that(instances.instance1().equals(instances.instance1())).isTrue();
    Truth.assertWithMessage(reflexive + INSTANCE2).that(instances.instance2().equals(instances.instance2())).isTrue();
    Truth.assertWithMessage(reflexive + INSTANCE3).that(instances.instance3().equals(instances.instance3())).isTrue();
    Truth.assertWithMessage(reflexive + OTHER_INSTANCE).that(instances.otherInstance().equals(instances.otherInstance())).isTrue();
    for (T instance : instances.moreInstances()) {
      Truth.assertWithMessage(reflexive + MORE_INSTANCES).that(instance.equals(instance)).isTrue();
    }
  }

  @Test
  default void testEqualsIsSymmetricAndTransitive() throws Exception {
    InstanceWrapper<T> instances = instances();
    assertSymmetric(INSTANCE1, INSTANCE2, instances.instance1(), instances.instance2());
    assertSymmetric(INSTANCE1, INSTANCE3, instances.instance1(), instances.instance3());
    assertSymmetric(INSTANCE2, INSTANCE3, instances.instance2(), instances.instance3());
  }

  @Test
  default void testEqualsIsConsistent() throws Exception {
    for (int i = 0; i < ITERATIONS; i++) {
      testEqualsWithRandomObject();
      testEqualsWithNull();
      testEqualsWithDifferentInstance();
      testEqualsIsReflexive();
      testEqualsIsSymmetricAndTransitive();
    }
  }

  @Test
  default void testHashCodeOfEqualsInstancesIsConsistent() throws Exception {
    InstanceWrapper<T> instances = instances();
    String hash = "hash code of {} should match that of {}";
    Truth.assertWithMessage(Messages.format(hash, INSTANCE1, INSTANCE2))
        .that(instances.instance1().hashCode())
        .isEqualTo(instances.instance2().hashCode());
    Truth.assertWithMessage(Messages.format(hash, INSTANCE1, INSTANCE3))
        .that(instances.instance1().hashCode())
        .isEqualTo(instances.instance3().hashCode());
    Truth.assertWithMessage(Messages.format(hash, INSTANCE2, INSTANCE3))
        .that(instances.instance2().hashCode())
        .isEqualTo(instances.instance3().hashCode());
  }

  @Test
  default void testHashCodeOfDifferentInstancesIsDifferent() throws Exception {
    InstanceWrapper<T> instances = instances();
    String hash = "hash code of {} should not match that of {}";
    Truth.assertWithMessage(Messages.format(hash, INSTANCE1, OTHER_INSTANCE))
        .that(instances.instance1().hashCode())
        .isNotEqualTo(instances.otherInstance().hashCode());
    Truth.assertWithMessage(Messages.format(hash, INSTANCE2, OTHER_INSTANCE))
        .that(instances.instance2().hashCode())
        .isNotEqualTo(instances.otherInstance().hashCode());
    Truth.assertWithMessage(Messages.format(hash, INSTANCE3, OTHER_INSTANCE))
        .that(instances.instance3().hashCode())
        .isNotEqualTo(instances.otherInstance().hashCode());
    for (T instance : instances.moreInstances()) {
      Truth.assertWithMessage(Messages.format(hash, INSTANCE1, MORE_INSTANCES))
          .that(instances.instance1().hashCode())
          .isNotEqualTo(instance.hashCode());
      Truth.assertWithMessage(Messages.format(hash, INSTANCE2, MORE_INSTANCES))
          .that(instances.instance1().hashCode())
          .isNotEqualTo(instance.hashCode());
      Truth.assertWithMessage(Messages.format(hash, INSTANCE3, MORE_INSTANCES))
          .that(instances.instance1().hashCode())
          .isNotEqualTo(instance.hashCode());
      Truth.assertWithMessage(Messages.format(hash, OTHER_INSTANCE, MORE_INSTANCES))
          .that(instances.instance1().hashCode())
          .isNotEqualTo(instance.hashCode());
    }
  }

  @Test
  default void testHashCodeIsConsistent() throws Exception {
    InstanceWrapper<T> instances = instances();
    int hash = instances.instance1().hashCode();
    int other = instances.otherInstance().hashCode();
    String consistent = "hash code should be consistent for ";
    for (int i = 0; i < ITERATIONS; i++) {
      Truth.assertWithMessage(consistent + INSTANCE1).that(instances.instance1().hashCode()).isEqualTo(hash);
      Truth.assertWithMessage(consistent + INSTANCE2).that(instances.instance2().hashCode()).isEqualTo(hash);
      Truth.assertWithMessage(consistent + INSTANCE3).that(instances.instance3().hashCode()).isEqualTo(hash);
      Truth.assertWithMessage(consistent + OTHER_INSTANCE).that(instances.otherInstance().hashCode()).isEqualTo(other);
    }
  }

  @Test
  default void testToStringOfEqualInstancesIsConsistent() throws Exception {
    InstanceWrapper<T> instances = instances();
    String hash = "toString of {} should match that of {}";
    Truth.assertWithMessage(Messages.format(hash, INSTANCE1, INSTANCE2))
        .that(instances.instance1().toString())
        .isEqualTo(instances.instance2().toString());
    Truth.assertWithMessage(Messages.format(hash, INSTANCE1, INSTANCE3))
        .that(instances.instance1().toString())
        .isEqualTo(instances.instance3().toString());
    Truth.assertWithMessage(Messages.format(hash, INSTANCE2, INSTANCE3))
        .that(instances.instance2().toString())
        .isEqualTo(instances.instance3().toString());
  }

  @Test
  default void testToStringOfDifferentInstancesIsDifferent() throws Exception {
    InstanceWrapper<T> instances = instances();
    String hash = "toString of {} should not match that of {}";
    Truth.assertWithMessage(Messages.format(hash, INSTANCE1, OTHER_INSTANCE))
        .that(instances.instance1().toString())
        .isNotEqualTo(instances.otherInstance().toString());
    Truth.assertWithMessage(Messages.format(hash, INSTANCE2, OTHER_INSTANCE))
        .that(instances.instance2().toString())
        .isNotEqualTo(instances.otherInstance().toString());
    Truth.assertWithMessage(Messages.format(hash, INSTANCE3, OTHER_INSTANCE))
        .that(instances.instance3().toString())
        .isNotEqualTo(instances.otherInstance().toString());
    for (T instance : instances.moreInstances()) {
      Truth.assertWithMessage(Messages.format(hash, INSTANCE1, MORE_INSTANCES))
          .that(instances.instance1().toString())
          .isNotEqualTo(instance.toString());
      Truth.assertWithMessage(Messages.format(hash, INSTANCE2, MORE_INSTANCES))
          .that(instances.instance1().toString())
          .isNotEqualTo(instance.toString());
      Truth.assertWithMessage(Messages.format(hash, INSTANCE3, MORE_INSTANCES))
          .that(instances.instance1().toString())
          .isNotEqualTo(instance.toString());
      Truth.assertWithMessage(Messages.format(hash, OTHER_INSTANCE, MORE_INSTANCES))
          .that(instances.instance1().toString())
          .isNotEqualTo(instance.toString());
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  default void testComparable() throws Exception {
    InstanceWrapper<T> instances = instances();
    if (instances.comparable()) {
      Comparable<T> comparable1 = (Comparable<T>) instances.instance1();
      Comparable<T> comparable2 = (Comparable<T>) instances.instance2();
      Comparable<T> comparable3 = (Comparable<T>) instances.instance3();
      Comparable<T> otherComparable = (Comparable<T>) instances.otherInstance();

      String equal = "comparison of equal objects should return 0";
      Truth.assertWithMessage(equal).that(comparable1.compareTo(instances.instance1())).isEqualTo(0);
      Truth.assertWithMessage(equal).that(comparable1.compareTo(instances.instance2())).isEqualTo(0);
      Truth.assertWithMessage(equal).that(comparable1.compareTo(instances.instance3())).isEqualTo(0);

      Truth.assertWithMessage(equal).that(comparable2.compareTo(instances.instance1())).isEqualTo(0);
      Truth.assertWithMessage(equal).that(comparable2.compareTo(instances.instance2())).isEqualTo(0);
      Truth.assertWithMessage(equal).that(comparable2.compareTo(instances.instance3())).isEqualTo(0);

      Truth.assertWithMessage(equal).that(comparable3.compareTo(instances.instance1())).isEqualTo(0);
      Truth.assertWithMessage(equal).that(comparable3.compareTo(instances.instance2())).isEqualTo(0);
      Truth.assertWithMessage(equal).that(comparable3.compareTo(instances.instance3())).isEqualTo(0);

      Truth.assertWithMessage(equal).that(otherComparable.compareTo(instances.otherInstance())).isEqualTo(0);

      String notEqual = "comparison of non-equal objects should return a non-zero value";
      Truth.assertWithMessage(notEqual).that(comparable1.compareTo(instances.otherInstance())).isNotEqualTo(0);
      Truth.assertWithMessage(notEqual).that(comparable2.compareTo(instances.otherInstance())).isNotEqualTo(0);
      Truth.assertWithMessage(notEqual).that(comparable3.compareTo(instances.otherInstance())).isNotEqualTo(0);

      for (T instance : instances.moreInstances()) {
        Truth.assertWithMessage(notEqual).that(comparable1.compareTo(instance)).isNotEqualTo(0);
        Truth.assertWithMessage(notEqual).that(comparable2.compareTo(instance)).isNotEqualTo(0);
        Truth.assertWithMessage(notEqual).that(comparable3.compareTo(instance)).isNotEqualTo(0);
        Truth.assertWithMessage(notEqual).that(otherComparable.compareTo(instance)).isNotEqualTo(0);
      }
    }
  }

  private void assertNotEqual(String name, String other, T instance, Object o) {
    String message = name + " should not be equal to " + other;
    Truth.assertWithMessage(message).that(instance).isNotEqualTo(o);
    Truth.assertWithMessage(message).that(o).isNotEqualTo(instance);
  }

  private void assertSymmetric(String firstName, String secondName, T first, T second) {
    String symmetric = "equals should be symmetric for ";
    Truth.assertWithMessage(symmetric + firstName + " and " + secondName)
        .that(first.equals(second) && second.equals(first))
        .isTrue();
  }

  /**
   * Wrapper around instances used to test the equals, hashCode and toString contract.
   *
   * <p>The user should provide 3 instances that are equal, but not the same through a supplier, another instance not equal to the first 3, and
   * optionally additional instances.
   *
   * @param <T> The type of the object under test
   */
  final class InstanceWrapper<T> {

    private final T instance1;
    private final T instance2;
    private final T instance3;
    private final T otherInstance;
    private final List<T> moreInstances;
    private final List<T> allInstances;
    private final Class<?> type;
    private final boolean comparable;

    /**
     * Creates a new instance wrapper using the supplier to create 3 equal instances, but not same.
     *
     * @param instance the supplier to create 3 instances equal but not same
     * @param other the other instance, different from the one created by the supplier
     * @param more additional instances
     */
    @SafeVarargs
    public InstanceWrapper(Supplier<T> instance, T other, T... more) {
      super();
      this.instance1 = instance.get();
      this.instance2 = instance.get();
      this.instance3 = instance.get();

      this.otherInstance = other;

      // check that instances are not null
      String notNull = " should not be null";
      Truth.assertWithMessage(INSTANCE1 + notNull).that(instance1).isNotNull();
      Truth.assertWithMessage(INSTANCE2 + notNull).that(instance2).isNotNull();
      Truth.assertWithMessage(INSTANCE3 + notNull).that(instance3).isNotNull();
      Truth.assertWithMessage(OTHER_INSTANCE + notNull).that(otherInstance).isNotNull();
      List<T> moreAsList = Lists.newArrayList();
      for (T t : more) {
        moreAsList.add(t);
        Truth.assertWithMessage(MORE_INSTANCES + notNull).that(t).isNotNull();
      }

      // check that instances are not the same
      String notSame = " should not be the same as ";
      Truth.assertWithMessage(INSTANCE1 + notSame + INSTANCE2).that(instance1).isNotSameInstanceAs(instance2);
      Truth.assertWithMessage(INSTANCE1 + notSame + INSTANCE3).that(instance1).isNotSameInstanceAs(instance3);
      Truth.assertWithMessage(INSTANCE1 + notSame + OTHER_INSTANCE).that(instance1).isNotSameInstanceAs(otherInstance);
      Truth.assertWithMessage(INSTANCE2 + notSame + INSTANCE3).that(instance2).isNotSameInstanceAs(instance3);
      Truth.assertWithMessage(INSTANCE2 + notSame + OTHER_INSTANCE).that(instance2).isNotSameInstanceAs(otherInstance);
      Truth.assertWithMessage(INSTANCE3 + notSame + OTHER_INSTANCE).that(instance3).isNotSameInstanceAs(otherInstance);

      Truth.assertWithMessage("additional instances should all be different").that(more.length).isEqualTo(Set.copyOf(moreAsList).size());

      this.moreInstances = List.copyOf(moreAsList);
      this.allInstances = ImmutableList.<T>builder()
          .add(instance1)
          .add(instance2)
          .add(instance3)
          .add(otherInstance)
          .addAll(moreAsList)
          .build();

      this.type = instance1.getClass();
      // check that all instances are of the same type
      String sameType = " should be of the same type as instance1";
      Truth.assertWithMessage(INSTANCE2 + sameType).that(instance2.getClass()).isEqualTo(type);
      Truth.assertWithMessage(INSTANCE3 + sameType).that(instance3.getClass()).isEqualTo(type);
      Truth.assertWithMessage(OTHER_INSTANCE + sameType).that(otherInstance.getClass()).isEqualTo(type);
      for (T t : more) {
        Truth.assertWithMessage(MORE_INSTANCES + sameType).that(t.getClass()).isEqualTo(type);
      }

      this.comparable = instance1 instanceof Comparable;
    }

    public T instance1() {
      return instance1;
    }

    public T instance2() {
      return instance2;
    }

    public T instance3() {
      return instance3;
    }

    public T otherInstance() {
      return otherInstance;
    }

    public List<T> moreInstances() {
      return moreInstances;
    }

    public List<T> allInstances() {
      return allInstances;
    }

    public Class<?> type() {
      return type;
    }

    public boolean comparable() {
      return comparable;
    }

  }

}
