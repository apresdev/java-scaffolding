package dev.apres.scaffolding.db.starrocks;

import com.github.dockerjava.api.command.InspectContainerResponse;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;
import dev.apres.scaffolding.log.LogAwareSingleton;

public class StarRocksContainer<C extends StarRocksContainer<C>> extends GenericContainer<C> {

  private static final String DATABASE = "test";
  public static final int STAR_ROCKS_PORT = 9030;

  public StarRocksContainer() {
    this("starrocks/allin1-ubuntu:latest");
  }

  public StarRocksContainer(String dockerImageName) {
    this(DockerImageName.parse(dockerImageName));
  }

  public StarRocksContainer(DockerImageName dockerImageName) {
    super(dockerImageName);
    addExposedPort(STAR_ROCKS_PORT);
    waitingFor(Wait.forSuccessfulCommand("grep \"Received first heartbeat\" starrocks/be/log/be.INFO"));
  }

  public String username() {
    return "root";
  }

  public String database() {
    return DATABASE;
  }

  @Override
  protected void containerIsStarted(InspectContainerResponse containerInfo) {
    JdbcConnector<StarRocksConfig> starRocksConnector = LogAwareSingleton.build(() -> (JdbcConnector<StarRocksConfig>) new StarRocksConnector(
        _StarRocksConfig.builder()
            .name("test")
            .host(getHost())
            .port(getMappedPort(STAR_ROCKS_PORT))
            .username(username())
            .database("information_schema")
            .build(),
        null
    ));
    starRocksConnector.init();
    starRocksConnector.execute("CREATE DATABASE " + DATABASE);
    starRocksConnector.terminate();
  }

}
