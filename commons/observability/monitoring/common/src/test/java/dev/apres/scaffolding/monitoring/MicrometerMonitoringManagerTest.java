package dev.apres.scaffolding.monitoring;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.Meter.Id;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Metrics;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.composite.CompositeMeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.monitoring.MonitoringConfig.JvmMonitoringConfig;
import dev.apres.scaffolding.monitoring.MonitoringConfig.SystemMonitoringConfig;
import dev.apres.scaffolding.test.BaseTest;

class MicrometerMonitoringManagerTest extends BaseTest {

  private static final JvmMonitoringConfig JVM = _JvmMonitoringConfig.builder()
      .classLoader(false)
      .memory(false)
      .garbageCollection(false)
      .heapPressure(false)
      .compilation(false)
      .threads(false)
      .info(false)
      .build();
  private static final SystemMonitoringConfig SYSTEM = _SystemMonitoringConfig.builder()
      .processor(false)
      .disks(Set.of())
      .fileDescriptors(false)
      .uptime(false)
      .build();
  private static final MonitoringConfig CONFIG = _MonitoringConfig.builder()
      .putTag("env", "test")
      .putTag("server", "localhost")
      .jvm(JVM)
      .system(SYSTEM)
      .log(false)
      .build();

  @Mock
  private Terminator terminator;

  private MicrometerMonitoringManager manager;
  private MeterRegistry registry;

  @BeforeEach
  void beforeEach() throws Exception {
    manager = new MicrometerMonitoringManager(new CompositeMeterRegistry());
    registry = new SimpleMeterRegistry();
  }

  @AfterEach
  void afterEach() throws Exception {
    manager.terminate();
  }

  @Test
  void testDefaultRegistry() throws Exception {
    manager = LogAwareSingleton.build(MicrometerMonitoringManager::new);
    Truth.assertThat(manager.registry()).isSameInstanceAs(Metrics.globalRegistry);
  }

  @Test
  void testRegister() throws Exception {
    manager.register(terminator);
    verify(terminator).register(manager, Priority.LOW);
  }

  @Test
  void testNoMetrics() throws Exception {
    manager.init(
        Set.of(
            new JvmMetricsBinder(),
            new SystemMetricsBinder(),
            new LogMetricsBinder()
        ),
        Set.of(registry),
        CONFIG
    );
    Truth.assertThat(registry.getMeters()).isEmpty();
  }

  @Test
  void testNoBinders() throws Exception {
    manager.init(Set.of(), Set.of(registry), _MonitoringConfig.builder().build());
    Truth.assertThat(registry.getMeters()).isEmpty();
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("metrics")
  void testClassLoaderMetrics(MonitoringConfig config, String pattern) throws Exception {
    manager.init(
        Set.of(
            new JvmMetricsBinder(),
            new SystemMetricsBinder(),
            new LogMetricsBinder()
        ),
        Set.of(registry),
        config
    );
    assertMeters(pattern);
  }

  @SuppressWarnings("unchecked")
  @Test
  void testTerminateException() throws Exception {
    List<AutoCloseable> closeables = getField(manager, List.class);
    AtomicBoolean closed = new AtomicBoolean();
    closeables.add(() -> {
      throw new Exception("error");
    });
    closeables.add(() -> closed.set(true));
    manager.terminate();
    Truth.assertThat(closed.get()).isTrue();
  }

  private void assertMeters(String pattern) {
    List<Meter> meters = registry.getMeters();
    Truth.assertThat(meters).isNotEmpty();
    for (Meter meter : meters) {
      Id id = meter.getId();
      Truth.assertThat(id.getName()).matches(pattern);
      Truth.assertThat(id.getTags()).containsAtLeast(Tag.of("env", "test"), Tag.of("server", "localhost"));
    }
  }

  private static Stream<Arguments> metrics() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(
            jvm(_JvmMonitoringConfig.builder()
                    .from(JVM)
                    .classLoader(true)
                    .build()
            ),
            "jvm\\.classes\\..*"
        ))
        .add(Arguments.of(
            jvm(_JvmMonitoringConfig.builder()
                    .from(JVM)
                    .memory(true)
                    .build()
            ),
            "jvm\\.(buffer|memory)\\..*"
        ))
        .add(Arguments.of(
            jvm(_JvmMonitoringConfig.builder()
                    .from(JVM)
                    .garbageCollection(true)
                    .build()
            ),
            "jvm\\.gc\\..*"
        ))
        .add(Arguments.of(
            jvm(_JvmMonitoringConfig.builder()
                    .from(JVM)
                    .heapPressure(true)
                    .build()
            ),
            "jvm.*gc.*"
        ))
        .add(Arguments.of(
            jvm(_JvmMonitoringConfig.builder()
                    .from(JVM)
                    .compilation(true)
                    .build()
            ),
            "jvm\\.compilation\\..*"
        ))
        .add(Arguments.of(
            jvm(_JvmMonitoringConfig.builder()
                    .from(JVM)
                    .threads(true)
                    .build()
            ),
            "jvm\\.threads\\..*"
        ))
        .add(Arguments.of(
            jvm(_JvmMonitoringConfig.builder()
                    .from(JVM)
                    .info(true)
                    .build()
            ),
            "jvm\\.info"
        ))

        .add(Arguments.of(
            system(_SystemMonitoringConfig.builder()
                       .from(SYSTEM)
                       .processor(true)
                       .build()
            ),
            "(system|process)\\.(cpu|load)\\..*"
        ))
        .add(Arguments.of(
            system(_SystemMonitoringConfig.builder()
                       .from(SYSTEM)
                       .fileDescriptors(true)
                       .build()
            ),
            "process\\.files\\..*"
        ))
        .add(Arguments.of(
            system(_SystemMonitoringConfig.builder()
                       .from(SYSTEM)
                       .uptime(true)
                       .build()
            ),
            "process\\..*time"
        ))
        .add(Arguments.of(
            system(_SystemMonitoringConfig.builder()
                       .from(SYSTEM)
                       .addDisk("/")
                       .addDisk("/data")
                       .build()
            ),
            "disk\\.(free|total)"
        ))

        .add(Arguments.of(
            _MonitoringConfig.builder()
                .from(CONFIG)
                .log(true)
                .build(),
            "log4j2\\.events"
        ))
        .build();
  }

  private static MonitoringConfig jvm(JvmMonitoringConfig jvm) {
    return _MonitoringConfig.builder()
        .from(CONFIG)
        .jvm(jvm)
        .build();
  }

  private static MonitoringConfig system(SystemMonitoringConfig system) {
    return _MonitoringConfig.builder()
        .from(CONFIG)
        .system(system)
        .build();
  }

}
