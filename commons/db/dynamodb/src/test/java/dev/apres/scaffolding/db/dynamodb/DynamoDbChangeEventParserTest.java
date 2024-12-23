package dev.apres.scaffolding.db.dynamodb;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.amazonaws.services.lambda.runtime.events.models.dynamodb.AttributeValue;
import com.google.common.base.Charsets;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.db.table.TableChangeEvent.Action;
import dev.apres.scaffolding.db.table.TableChangeEventParser.Options;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.test.BaseTest;

class DynamoDbChangeEventParserTest extends BaseTest {

  private static final String CREATE_INPUT =
      """
      {
        "awsRegion": "us-east-2",
        "dynamodb": {
          "ApproximateCreationDateTime": 1726755289,
          "Keys": {
            "pk": {
              "S": "Global:*"
            },
            "sk": {
              "S": "Procedure:0047U"
            }
          },
          "NewImage": {
            "createdAt": {
              "S": "2024-04-17T14:18:17.000Z"
            },
            "deletedAt": {
              "S": ""
            },
            "id": {
              "S": "0047U"
            },
            "name": {
              "S": "Prostate cancer genome testing (various)"
            },
            "pk": {
              "S": "Global:*"
            },
            "sk": {
              "S": "Procedure:0047U"
            },
            "updatedAt": {
              "S": "2024-04-17T14:18:17.000Z"
            },
            "optional": {
              "NULL": true
            }
          },
          "SequenceNumber": "37689500001544920491253256",
          "SizeBytes": 180,
          "StreamViewType": "NEW_AND_OLD_IMAGES"
        },
        "eventID": "57d18d5165e0875e53202b76c80020cf",
        "eventName": "INSERT",
        "eventSource": "aws:dynamodb",
        "eventVersion": "1.1",
        "eventSourceARN": "arn:aws:dynamodb:us-east-2:339712977894:table/339712977894-dev-us-east-2-backend/stream/2024-09-10T21:07:11.514"
      }
      """;

  private DynamoDbChangeEventParser parser;

  @BeforeEach
  void beforeEach() throws Exception {
    parser = new DynamoDbChangeEventParser();
  }

  @Test
  void testCreate() {
    final var output = parser.parse(CREATE_INPUT);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.action()).isEqualTo(Action.CREATE);
    Truth.assertThat(output.entity().name()).isEqualTo("Procedure");
    Truth.assertThat(output.columns()).isEqualTo(
        Map.of(
            "id", "0047U",
            "name", "Prostate cancer genome testing (various)",
            "optional", Null.INSTANCE,
            "createdAt", "2024-04-17T14:18:17.000Z",
            "updatedAt", "2024-04-17T14:18:17.000Z",
            "deletedAt", ""
        )
    );
  }

  @Test
  void testCreatePreserveKeys() {
    final var output = parser.parse(CREATE_INPUT, EnumFlags.of(Options.PRESERVE_KEYS));

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.action()).isEqualTo(Action.CREATE);
    Truth.assertThat(output.entity().name()).isEqualTo("Procedure");
    Truth.assertThat(output.columns()).isEqualTo(
        Map.of(
            "pk", "Global:*",
            "sk", "Procedure:0047U",
            "id", "0047U",
            "name", "Prostate cancer genome testing (various)",
            "optional", Null.INSTANCE,
            "createdAt", "2024-04-17T14:18:17.000Z",
            "updatedAt", "2024-04-17T14:18:17.000Z",
            "deletedAt", ""
        )
    );
  }

  @Test
  void testHardDelete() {
    final var input =
        """
        {
          "awsRegion": "us-east-2",
          "dynamodb": {
            "ApproximateCreationDateTime": 1726755289,
            "Keys": {
              "pk": {
                "S": "Global:*"
              },
              "sk": {
                "S": "Procedure:0047U"
              }
            },
            "SequenceNumber": "37689500001544920491253256",
            "SizeBytes": 180,
            "StreamViewType": "NEW_AND_OLD_IMAGES"
          },
          "eventID": "57d18d5165e0875e53202b76c80020cf",
          "eventName": "REMOVE",
          "eventSource": "aws:dynamodb",
          "eventVersion": "1.1",
          "eventSourceARN": "arn:aws:dynamodb:us-east-2:339712977894:table/339712977894-dev-us-east-2-backend/stream/2024-09-10T21:07:11.514"
        }
        """;

    final var output = parser.parse(input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.action()).isEqualTo(Action.DELETE);
    Truth.assertThat(output.entity().name()).isEqualTo("Procedure");
    Truth.assertThat(output.columns()).isEmpty();
  }

  @Test
  void testSoftDelete() {
    final var input =
        """
        {
          "awsRegion": "us-east-2",
          "dynamodb": {
            "ApproximateCreationDateTime": 1726755289,
            "Keys": {
              "pk": {
                "S": "Global:*"
              },
              "sk": {
                "S": "Procedure:0047U"
              }
            },
            "OldImage": {
              "createdAt": {
                "S": "2024-04-17T14:18:17.000Z"
              },
              "deletedAt": {
                "S": ""
              },
              "id": {
                "S": "0047U"
              },
              "name": {
                "S": "Prostate cancer genome testing (various)"
              },
              "pk": {
                "S": "Global:*"
              },
              "sk": {
                "S": "Procedure:0047U"
              },
              "updatedAt": {
                "S": "2024-04-17T14:18:17.000Z"
              }
            },
            "NewImage": {
              "createdAt": {
                "S": "2024-04-17T14:18:17.000Z"
              },
              "deletedAt": {
                "S": "2024-04-27T14:18:17.000Z"
              },
              "id": {
                "S": "0047U"
              },
              "name": {
                "S": "Prostate cancer genome testing (various)"
              },
              "pk": {
                "S": "Global:*"
              },
              "sk": {
                "S": "Procedure:0047U"
              },
              "updatedAt": {
                "S": "2024-04-17T14:18:17.000Z"
              }
            },
            "SequenceNumber": "37689500001544920491253256",
            "SizeBytes": 180,
            "StreamViewType": "NEW_AND_OLD_IMAGES"
          },
          "eventID": "57d18d5165e0875e53202b76c80020cf",
          "eventName": "MODIFY",
          "eventSource": "aws:dynamodb",
          "eventVersion": "1.1",
          "eventSourceARN": "arn:aws:dynamodb:us-east-2:339712977894:table/339712977894-dev-us-east-2-backend/stream/2024-09-10T21:07:11.514"
        }
        """;

    final var output = parser.parse(input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.action()).isEqualTo(Action.DELETE);
    Truth.assertThat(output.entity().name()).isEqualTo("Procedure");
    Truth.assertThat(output.columns()).isEqualTo(
        Map.of(
            "id", "0047U",
            "name", "Prostate cancer genome testing (various)",
            "createdAt", "2024-04-17T14:18:17.000Z",
            "updatedAt", "2024-04-17T14:18:17.000Z",
            "deletedAt", "2024-04-27T14:18:17.000Z"
        )
    );
  }

  @Test
  void testUpdate() {
    final var input =
        """
        {
          "awsRegion": "us-east-2",
          "dynamodb": {
            "ApproximateCreationDateTime": 1726755289,
            "Keys": {
              "pk": {
                "S": "Global:*"
              },
              "sk": {
                "S": "Procedure:0047U"
              }
            },
            "OldImage": {
              "createdAt": {
                "S": "2024-04-17T14:18:17.000Z"
              },
              "deletedAt": {
                "S": ""
              },
              "id": {
                "S": "0047U"
              },
              "name": {
                "S": "Prostate cancer genome testing (various)"
              },
              "pk": {
                "S": "Global:*"
              },
              "sk": {
                "S": "Procedure:0047U"
              },
              "updatedAt": {
                "S": "2024-04-17T14:18:17.000Z"
              }
            },
            "NewImage": {
              "createdAt": {
                "S": "2024-04-17T14:18:17.000Z"
              },
              "deletedAt": {
                "S": ""
              },
              "id": {
                "S": "0047U"
              },
              "name": {
                "S": "Prostate cancer genome testing"
              },
              "pk": {
                "S": "Global:*"
              },
              "sk": {
                "S": "Procedure:0047U"
              },
              "updatedAt": {
                "S": "2024-04-18T14:18:17.000Z"
              }
            },
            "SequenceNumber": "37689500001544920491253256",
            "SizeBytes": 180,
            "StreamViewType": "NEW_AND_OLD_IMAGES"
          },
          "eventID": "57d18d5165e0875e53202b76c80020cf",
          "eventName": "MODIFY",
          "eventSource": "aws:dynamodb",
          "eventVersion": "1.1",
          "eventSourceARN": "arn:aws:dynamodb:us-east-2:339712977894:table/339712977894-dev-us-east-2-backend/stream/2024-09-10T21:07:11.514"
        }
        """;

    final var output = parser.parse(input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.action()).isEqualTo(Action.UPDATE);
    Truth.assertThat(output.entity().name()).isEqualTo("Procedure");
    Truth.assertThat(output.columns()).isEqualTo(
        Map.of(
            "id", "0047U",
            "name", "Prostate cancer genome testing",
            "createdAt", "2024-04-17T14:18:17.000Z",
            "updatedAt", "2024-04-18T14:18:17.000Z",
            "deletedAt", ""
        )
    );
  }

  @Test
  void testProvideInvalidJson() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> {
          final var input = "this is not json";
          parser.parse(input);
        }
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("not a valid dynamoDb stream record");

  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("mapCases")
  void testMap(@Nonnull final String ignored, @Nonnull final AttributeValue input, @Nullable Object expected) {
    final var output = parser.map(input);

    Truth.assertThat(output).isEqualTo(expected);

  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("deletedAtCases")
  void testDeletedAt(@Nonnull final String ignored, @Nonnull final Map<String, AttributeValue> image, @Nullable String expected) {
    final var output = parser.deletedAt(image);

    Truth.assertThat(output).isEqualTo(expected);

  }

  @Test
  void testMapEmptyAttributeValue() {

    final var cause = assertThrows(
        IllegalStateException.class,
        () -> {
          parser.map(new AttributeValue());
        }
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("unsupported AttributeValue: {}");

  }

  @Test
  void testMapNonNumber() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> {
          parser.map(new AttributeValue().withN("foo bar"));
        }
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("not a number");

  }

  @Test
  void testMapNonNumberSet() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> {
          parser.map(new AttributeValue().withNS("foo", "bar"));
        }
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("not a number");

  }

  static Stream<Arguments> mapCases() {
    return Stream.of(
        // String
        Arguments.of("String", new AttributeValue().withS("TEST"), "TEST"),

        // Numbers
        Arguments.of("Number: Long", new AttributeValue().withN("1"), 1L),
        Arguments.of("Number: Double", new AttributeValue().withN("2.3"), 2.3),

        // Binary
        Arguments.of(
            "Binary",
            new AttributeValue().withB(ByteBuffer.wrap("1".getBytes(Charsets.UTF_8))),
            ByteBuffer.wrap("1".getBytes(Charsets.UTF_8))
        ),

        // String Set
        Arguments.of("String Set", new AttributeValue().withSS("foo", "bar"), List.of("foo", "bar")),

        // Number Set
        Arguments.of("Number Set", new AttributeValue().withNS(List.of("1", "2.3")), List.of(1L, 2.3)),

        // Binary Set
        Arguments.of(
            "Binary Set",
            new AttributeValue().withBS(
                ByteBuffer.wrap("foo".getBytes(Charsets.UTF_8)),
                ByteBuffer.wrap("bar".getBytes(Charsets.UTF_8))
            ),
            List.of(
                ByteBuffer.wrap("foo".getBytes(Charsets.UTF_8)),
                ByteBuffer.wrap("bar".getBytes(Charsets.UTF_8))
            )
        ),

        // List
        Arguments.of(
            "List",
            new AttributeValue().withL(
                new AttributeValue().withS("Test"),
                new AttributeValue().withN("2.3")
            ),
            List.of(
                "Test",
                2.3
            )
        ),

        // Map
        Arguments.of(
            "Map",
            new AttributeValue().withM(
                Map.of(
                    "foo", new AttributeValue().withS("Test"),
                    "bar", new AttributeValue().withN("2.3")
                )
            ),
            Map.of(
                "foo", "Test",
                "bar", 2.3
            )
        ),

        // Null
        Arguments.of("Null", new AttributeValue().withNULL(true), Null.INSTANCE),

        // Boolean
        Arguments.of("Boolean: true", new AttributeValue().withBOOL(true), Boolean.TRUE),
        Arguments.of("Boolean: false", new AttributeValue().withNULL(false).withBOOL(false), Boolean.FALSE)
    );

  }

  static Stream<Arguments> deletedAtCases() {
    return Stream.of(
        Arguments.of("null image", null, null),
        Arguments.of("missing property", Map.of(), null),
        Arguments.of("empty property", Map.of("deletedAt", new AttributeValue().withS("")), null),
        Arguments.of("non-string property", Map.of("deletedAt", new AttributeValue().withN("1")), null)
    );

  }

}
