package dev.apres.scaffolding.db.sql.jdbc;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import io.micrometer.observation.ObservationFilter;
import io.micrometer.observation.ObservationHandler;
import io.micrometer.tracing.Tracer;
import net.ttddyy.observation.tracing.ConnectionTracingObservationHandler;
import net.ttddyy.observation.tracing.HikariJdbcObservationFilter;
import net.ttddyy.observation.tracing.QueryTracingObservationHandler;
import net.ttddyy.observation.tracing.ResultSetTracingObservationHandler;

@Module
public interface JdbcTracingModule {

  @Provides
  @Singleton
  static ObservationHandler<?> provideConnectionTracingHandler(Tracer tracer) {
    return new ConnectionTracingObservationHandler(tracer);
  }

  @Provides
  @Singleton
  static ObservationHandler<?> provideQueryTracingHandler(Tracer tracer) {
    return new QueryTracingObservationHandler(tracer);
  }

  @Provides
  @Singleton
  static ObservationHandler<?> provideResultSetTracingHandler(Tracer tracer) {
    return new ResultSetTracingObservationHandler(tracer);
  }

  @Provides
  @Singleton
  static ObservationFilter provideHikariObservationFilter() {
    return new HikariJdbcObservationFilter();
  }

}
