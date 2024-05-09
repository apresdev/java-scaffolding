package dev.apres.scaffolding.serde.jackson.config;

import java.io.IOException;
import java.time.ZonedDateTime;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.serde.DeserializationContext;
import dev.apres.scaffolding.serde.SerializationContext;

@Singleton
/* default */ final class ZonedDateTimeModule extends SimpleModule {

  @Inject
  /* default */ ZonedDateTimeModule(Dates dates) {
    super();
    addSerializer(ZonedDateTime.class, new ZonedDateTimeSerializer(dates));
    addKeySerializer(ZonedDateTime.class, new ZonedDateTimeKeySerializer(dates));
    addDeserializer(ZonedDateTime.class, new ZonedDateTimeDeserializer(dates));
    addKeyDeserializer(ZonedDateTime.class, new ZonedDateTimeKeyDeserializer(dates));
  }

  @Override
  public void setupModule(SetupContext context) {
    // register Jackson's JavaTimeModule for all serde of java.time classes
    new JavaTimeModule().setupModule(context);
    // then setup this module to override the behaviour for ZonedDateTime
    super.setupModule(context);
  }

  private static String write(Dates dates, SerializerProvider serializers, ZonedDateTime date) {
    SerializationContext context = (SerializationContext) serializers.getConfig().getAttributes().getAttribute(SerializationContext.class);
    return context.dateTimeFormatter().format(dates.toZone(date, context.timeZone()));
  }

  private static ZonedDateTime read(Dates dates, com.fasterxml.jackson.databind.DeserializationContext ctx, String formattedDate) {
    DeserializationContext context = (DeserializationContext) ctx.getAttribute(DeserializationContext.class);
    ZonedDateTime date = dates.parse(formattedDate, context.dateTimeFormatter());
    return dates.toZone(date, context.timeZone());
  }

  private static class ZonedDateTimeSerializer extends JsonSerializer<ZonedDateTime> {

    private final Dates dates;

    /* default */ ZonedDateTimeSerializer(Dates dates) {
      super();
      this.dates = dates;
    }

    @Override
    public void serialize(ZonedDateTime value, JsonGenerator generator, SerializerProvider serializers) throws IOException {
      generator.writeString(write(dates, serializers, value));
    }

  }

  private static class ZonedDateTimeKeySerializer extends JsonSerializer<ZonedDateTime> {

    private final Dates dates;

    /* default */ ZonedDateTimeKeySerializer(Dates dates) {
      super();
      this.dates = dates;
    }

    @Override
    public void serialize(ZonedDateTime value, JsonGenerator generator, SerializerProvider serializers) throws IOException {
      generator.writeFieldName(write(dates, serializers, value));
    }

  }

  private static class ZonedDateTimeDeserializer extends JsonDeserializer<ZonedDateTime> {

    private final Dates dates;

    /* default */ ZonedDateTimeDeserializer(Dates dates) {
      super();
      this.dates = dates;
    }

    @Override
    public ZonedDateTime deserialize(JsonParser parse, com.fasterxml.jackson.databind.DeserializationContext ctx) throws IOException {
      return read(dates, ctx, parse.readValueAs(String.class));
    }

  }

  private static class ZonedDateTimeKeyDeserializer extends KeyDeserializer {

    private final Dates dates;

    /* default */ ZonedDateTimeKeyDeserializer(Dates dates) {
      super();
      this.dates = dates;
    }

    @Override
    public Object deserializeKey(String key, com.fasterxml.jackson.databind.DeserializationContext ctx) throws IOException {
      return read(dates, ctx, key);
    }

  }

}
