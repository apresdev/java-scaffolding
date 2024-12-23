package dev.apres.scaffolding.db.dynamodb;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.AttributeValue;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableMap;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableChangeEvent;
import dev.apres.scaffolding.db.table.TableChangeEvent.Action;
import dev.apres.scaffolding.db.table.TableChangeEventParser;
import dev.apres.scaffolding.db.table._TableChangeEvent;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.flags.Flags;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.util.Firsts;

@Singleton
/* default */ class DynamoDbChangeEventParser implements TableChangeEventParser {

  /**
   * The JSON Mapper used to deserialize the lambda DynamoDB change event. Note, I'm not using the Serde framework here as we need specific features
   * enabled on the mapper.
   */
  private static final JsonMapper MAPPER = JsonMapper.builder()
      .configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true)
      .build();

  @Inject
  /* default */ DynamoDbChangeEventParser() {
    super();
  }

  @Nonnull
  @Override
  public TableChangeEvent parse(@Nonnull final String payload, @Nonnull Flags<Options> flags) {

    try {
      final var record = MAPPER.readValue(
          payload,
          DynamodbEvent.DynamodbStreamRecord.class
      );

      return _TableChangeEvent.builder()
          .action(this.action(record))
          .entity(this.entity(record))
          .columns(this.columns(record, flags.has(Options.PRESERVE_KEYS)))
          .build();

    } catch (final JsonProcessingException e) {
      throw new InvalidArgumentException("not a valid dynamoDb stream record", e);
    }
  }

  /**
   * Maps a DynamoDb AttributeValue into a simple Java Object.
   *
   * @param av The DynamoDb AttributeValue.
   * @return The simple Java Object.
   */
  @VisibleForTesting
  @Nullable
  Object map(@Nonnull final AttributeValue av) {

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // First, check to the value is null
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (null != av.isNULL() && av.isNULL()) {
      return Null.INSTANCE;
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // First, try to find any non-null value.
    // I'm attempting to order the checks such that the most common values appear first, to speed up the checks inside of Firsts.nonNull(...).
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    return Firsts.nonNull(

            // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            // Singletons first.
            // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            // String
            av.getS(),

            // Number
            Optional.ofNullable(av.getN())
                .map(n -> {
                  try {
                    return NumberFormat.getInstance().parse(av.getN());
                  } catch (final ParseException e) {
                    throw new InvalidArgumentException("not a number", e);
                  }
                })
                .orElse(null),

            // Boolean
            av.getBOOL(),

            // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            // Arrays second.
            // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            // String Set,
            av.getSS(),

            // Number Set
            Optional.ofNullable(av.getNS())
                .map(ns -> ns.stream()
                    .map(n -> {
                      try {
                        return NumberFormat.getInstance().parse(n);
                      } catch (final ParseException e) {
                        throw new InvalidArgumentException("not a number", e);
                      }
                    })
                    .collect(Collectors.toList()))
                .orElse(null),

            // List
            Optional.ofNullable(av.getL())
                .map(l -> l.stream().map(this::map).toList())
                .orElse(null),

            // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            // Objects third.
            // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            // Map
            Optional.ofNullable(av.getM())
                .map(m -> m.entrySet()
                    .stream()
                    .collect(
                        ImmutableMap.toImmutableMap(
                            Entry::getKey,
                            entry -> map(entry.getValue())
                        )
                    ))
                .orElse(null),

            // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            // Binary content last.
            // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            // Binary
            av.getB(),

            // Binary Set
            av.getBS()

        )
        .orElseThrow(
            () -> new IllegalStateException(
                Messages.format("unsupported AttributeValue: {}", av.toString())
            )
        );
  }

  @VisibleForTesting
  @Nullable
  String deletedAt(@Nullable final Map<String, AttributeValue> image) {
    if (null == image) {
      return null;
    }

    final var deletedAt = image.get("deletedAt");
    if (null == deletedAt) {
      return null;
    }

    final var stringVal = deletedAt.getS();
    if (null == stringVal) {
      return null;
    }

    if (stringVal.trim().isEmpty()) {
      return null;
    }

    return stringVal;
  }

  @Nonnull
  private TableChangeEvent.Action action(@Nonnull final DynamodbEvent.DynamodbStreamRecord record) {

    // Create
    if ("INSERT".equalsIgnoreCase(record.getEventName())) {
      return Action.CREATE;
    }

    // Hard Delete
    if ("REMOVE".equalsIgnoreCase(record.getEventName())) {
      return Action.DELETE;
    }

    // Soft Delete.
    // The current DynamoDbConnector does not support un-deleting a soft-delete.  Will need to consider this if and when support for un-delete is
    // added.
    final var previousDeletedAt = deletedAt(record.getDynamodb().getOldImage());
    final var currentDeletedAt = deletedAt(record.getDynamodb().getNewImage());
    if (previousDeletedAt == null && currentDeletedAt != null) {
      return Action.DELETE;
    }

    // Update
    return Action.UPDATE;
  }

  @Nonnull
  private EntityName entity(@Nonnull final DynamodbEvent.DynamodbStreamRecord record) {
    return EntityIdentifier.parse(
            record.getDynamodb().getKeys()
                .get("sk")
                .getS()
        )
        .entity();
  }

  @Nonnull
  private Map<String, Object> columns(@Nonnull final DynamodbEvent.DynamodbStreamRecord record, boolean preserveKeys) {

    final var newImage = record.getDynamodb().getNewImage();
    if (null != newImage) {
      return newImage.entrySet()
          .stream()
          .filter(entry -> preserveKeys || !("pk".equalsIgnoreCase(entry.getKey()) || "sk".equalsIgnoreCase(entry.getKey())))
          .collect(ImmutableMap.toImmutableMap(
              Entry::getKey,
              entry -> map(entry.getValue())
          ));

    }

    return Map.of();

  }

}
