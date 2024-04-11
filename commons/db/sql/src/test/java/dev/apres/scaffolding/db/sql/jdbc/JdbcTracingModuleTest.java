package dev.apres.scaffolding.db.sql.jdbc;

import com.google.common.truth.Truth;
import io.micrometer.tracing.Tracer;
import net.ttddyy.observation.tracing.ConnectionTracingObservationHandler;
import net.ttddyy.observation.tracing.HikariJdbcObservationFilter;
import net.ttddyy.observation.tracing.QueryTracingObservationHandler;
import net.ttddyy.observation.tracing.ResultSetTracingObservationHandler;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.test.BaseTest;

class JdbcTracingModuleTest extends BaseTest {

  @Mock
  private Tracer tracer;

  @Test
  void testConnectionHandler() throws Exception {
    Truth.assertThat(JdbcTracingModule.provideConnectionTracingHandler(tracer)).isInstanceOf(ConnectionTracingObservationHandler.class);
  }

  @Test
  void testQueryHandler() throws Exception {
    Truth.assertThat(JdbcTracingModule.provideQueryTracingHandler(tracer)).isInstanceOf(QueryTracingObservationHandler.class);
  }

  @Test
  void testResultSetHandler() throws Exception {
    Truth.assertThat(JdbcTracingModule.provideResultSetTracingHandler(tracer)).isInstanceOf(ResultSetTracingObservationHandler.class);
  }

  @Test
  void testFilter() throws Exception {
    Truth.assertThat(JdbcTracingModule.provideHikariObservationFilter()).isInstanceOf(HikariJdbcObservationFilter.class);
  }

}
