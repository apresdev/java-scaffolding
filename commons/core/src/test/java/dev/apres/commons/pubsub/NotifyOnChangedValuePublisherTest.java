package dev.apres.scaffolding.pubsub;

import java.util.List;
import java.util.function.BiFunction;
import javax.annotation.Nonnull;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.concurrent.TestExecutorService;
import dev.apres.scaffolding.test.BaseTest;

class NotifyOnChangedValuePublisherTest extends BaseTest {

  private NotifyOnChangedValuePublisher<MyData, ValueChangedEvent<MyData>> publisher;
  private MySubscriber subscriber1;
  private MySubscriber subscriber2;
  private BiFunction<MyData, MyData, ValueChangedEvent<MyData>> eventCreator;

  @BeforeEach
  void beforeEach() throws Exception {
    publisher = new NotifyOnChangedValuePublisher<>(new MyData("v1", 1));
    subscriber1 = new MySubscriber();
    subscriber2 = new MySubscriber();

    Truth.assertThat(publisher.hasSubscribers()).isFalse();

    publisher.register(subscriber1);
    publisher.register(new MyBadSubscriber());
    publisher.register(subscriber2);

    Truth.assertThat(publisher.hasSubscribers()).isTrue();

    Truth.assertThat(subscriber1.reference).isNull();
    Truth.assertThat(subscriber2.reference).isNull();

    eventCreator = (old, updated) -> new ValueChangedEvent<>(updated);
  }

  @Test
  void testUpdateWithSameInstance() throws Exception {
    MyData data = publisher.value();
    publisher.update(data, eventCreator);
    Truth.assertThat(subscriber1.reference).isNull();
    Truth.assertThat(subscriber2.reference).isNull();
    Truth.assertThat(publisher.value()).isSameInstanceAs(data);
  }

  @Test
  void testUpdateWithEqualsValue() throws Exception {
    MyData data = new MyData("v1", 1);
    publisher.update(data, eventCreator);
    assertValue(data);
  }

  @Test
  void testUpdateWithDifferentValue() throws Exception {
    MyData data = new MyData("v2", 2);
    publisher.update(data, eventCreator);
    assertValue(data);
  }

  @Test
  void testConcurrency() throws Exception {
    TestExecutorService executor = new TestExecutorService();
    List<MySubscriber> subscribers = Lists.newArrayList();
    for (int i = 0; i < 100; i++) {
      MySubscriber subscriber = new MySubscriber();
      subscribers.add(subscriber);
      executor.submit(() -> publisher.register(subscriber));
      int n = i;
      executor.submit(() -> publisher.update(new MyData("str", n), eventCreator));
    }
    executor.shutdownAndWaitForTasks();
    int last = subscriber1.reference.num();
    Truth.assertThat(last).isAtLeast(1);
    Truth.assertThat(subscriber2.reference.num()).isEqualTo(last);
    int notified = 0;
    for (MySubscriber subscriber : subscribers) {
      if (subscriber.reference != null) {
        notified++;
      }
    }
    Truth.assertThat(notified).isAtLeast(1);
    Truth.assertThat(notified).isAtMost(100);
  }

  private void assertValue(MyData expected) {
    Truth.assertThat(subscriber1.reference).isEqualTo(expected);
    Truth.assertThat(subscriber2.reference).isEqualTo(expected);
    Truth.assertThat(publisher.value()).isSameInstanceAs(expected);
  }

  private record MyData(String str, int num) {}

  private static class MySubscriber implements Subscriber<ValueChangedEvent<MyData>> {

    private MyData reference;

    @Override
    public void onEvent(@Nonnull ValueChangedEvent<MyData> event) {
      this.reference = event.newValue();
    }

  }

  private static class MyBadSubscriber implements Subscriber<ValueChangedEvent<MyData>> {

    @Override
    public void onEvent(@Nonnull ValueChangedEvent<MyData> event) {
      throw new RuntimeException("error");
    }

  }

}
