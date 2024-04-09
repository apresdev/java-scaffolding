package dev.apres.scaffolding.monitoring;

import java.util.Set;

import dev.apres.scaffolding.config.TestConfig;
import dev.apres.scaffolding.test.BaseTest;

class MonitoringConfigTest extends BaseTest implements TestConfig<MonitoringConfig> {

  @Override
  public InstanceWrapper<MonitoringConfig> instances() {
    return new InstanceWrapper<>(
        () -> _MonitoringConfig.builder()
            .putTag("env", "test")
            .jvm(
                _JvmMonitoringConfig.builder()
                    .classLoader(false)
                    .memory(false)
                    .garbageCollection(false)
                    .heapPressure(false)
                    .compilation(false)
                    .threads(false)
                    .info(false)
                    .build()
            )
            .system(_SystemMonitoringConfig.builder()
                        .processor(false)
                        .disks(Set.of())
                        .fileDescriptors(false)
                        .uptime(false)
                        .build())
            .log(false)
            .build(),
        _MonitoringConfig.builder().build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           tags:
             env: test
           jvm:
             cl: false
             mem: false
             gc: false
             hp: false
             compile: false
             threads: false
             info: false
           system:
             cpu: false
             disks: []
             fd: false
             uptime: false
           log: false
           """;
  }

  @Override
  public Flags flags() {
    return TestConfig.super.flags().alwaysValid();
  }

}
