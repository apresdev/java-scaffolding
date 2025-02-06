package dev.apres.scaffolding.db.dynamodb;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import software.amazon.awssdk.core.SdkNumber;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverterProvider;
import software.amazon.awssdk.enhanced.dynamodb.document.EnhancedDocument;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.db.table.filters.Expressions;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.test.BaseTest;

class DynamoDbConnectorTest extends BaseTest {

  @Mock
  private DynamoDbConfig config;

  @Mock
  private MonitoringManager monitoringManager;
  @Mock
  private MeterRegistry meterRegistry;

  @Mock
  private RuleEngine<TableFacts, TableFilterDecision> filterEngine;
  @Mock
  private RuleEngine<TableFacts, TableFieldAccessDecision> fieldAccessEngine;

  @Mock
  private TableKey collection;

  @Mock
  private EntityName entityName;

  @BeforeEach
  void setUp() {
    doReturn("myTestDb").when(config).name();
    doReturn(List.of()).when(fieldAccessEngine).execute(any());
  }

  @Test
  void testIsDeleted() {

    final var harness = new DynamoDbConnector(config, monitoringManager, filterEngine, fieldAccessEngine);

    Truth.assertThat(harness.isDeleted(null)).isFalse();
    Truth.assertThat(harness.isDeleted(Map.of())).isFalse();
    Truth.assertThat(
            harness.isDeleted(
                Map.of(
                    DynamoDbConnector.DELETED_AT, AttributeValue.fromN("123")
                )
            )
        )
        .isFalse();

    Truth.assertThat(
            harness.isDeleted(
                Map.of(
                    DynamoDbConnector.DELETED_AT, AttributeValue.fromS(ZonedDateTime.now().toString())
                )
            )
        )
        .isTrue();

  }

  @Test
  void testGenerateIdentifier() {

    final var stringBuilder = EnhancedDocument.builder().attributeConverterProviders(AttributeConverterProvider.defaultProvider());
    final var numberBuilder = EnhancedDocument.builder().attributeConverterProviders(AttributeConverterProvider.defaultProvider());
    final var booleanBuilder = EnhancedDocument.builder().attributeConverterProviders(AttributeConverterProvider.defaultProvider());

    final var stringId = DynamoDbConnector.generateIdentifier("test", s -> s, stringBuilder);
    final var numberId = DynamoDbConnector.generateIdentifier(123, n -> n, numberBuilder);
    final var booleanId = DynamoDbConnector.generateIdentifier(false, n -> n, booleanBuilder);

    Truth.assertThat(stringId).isEqualTo("test");
    Truth.assertThat(numberId).isEqualTo(123);
    Truth.assertThat(booleanId).isEqualTo(false);

    Truth.assertThat(stringBuilder.build().getString("id")).isEqualTo("test");
    Truth.assertThat(numberBuilder.build().getNumber("id")).isEqualTo(SdkNumber.fromInteger(123));
    Truth.assertThat(booleanBuilder.build().getBoolean("id")).isEqualTo(false);

  }

  @Test
  void testFilter() {

    final var filter1 = mock(ConditionalExpression.class);
    final var filter2 = mock(ConditionalExpression.class);

    final var decision1 = TableFilterDecision.of(filter1);
    final var decision2 = TableFilterDecision.of(filter2);

    final var harness = new DynamoDbConnector(config, monitoringManager, filterEngine, fieldAccessEngine);

    doReturn(List.of()).when(filterEngine).execute(any());
    Truth.assertThat(harness.filter(collection, entityName)).isEmpty();

    doReturn(List.of(decision1)).when(filterEngine).execute(any());
    Truth.assertThat(harness.filter(collection, entityName)).hasValue(filter1);

    doReturn(List.of(decision1, decision2)).when(filterEngine).execute(any());
    Truth.assertThat(harness.filter(collection, entityName)).hasValue(Expressions.and(filter1, filter2));

  }

  @Test
  void testCheck() throws Exception {
    final var harness = new DynamoDbConnector(config, monitoringManager, filterEngine, fieldAccessEngine);
    when(config.region()).thenReturn("us-east-1");
    when(monitoringManager.registry()).thenReturn(meterRegistry);
    when(config.table()).thenReturn("testTable");
    harness.init();
    final var status = harness.check();
    Truth.assertThat(status.healthy()).isFalse();
    Truth.assertThat(status.message()).isEqualTo("Error describing DynamoDb table: 'testTable'");
    Truth.assertThat(status.error().getMessage()).contains("Unable to load credentials from any of the providers");
  }

}
