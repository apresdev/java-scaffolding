package dev.apres.scaffolding.csv;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import javax.annotation.Nonnull;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.io.IoStreamException;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Loop;

/**
 * Simple character-delimited parser, with values optionally wrapped in quotes.
 */
public class CsvParser {

  private static final char QUOTE = '"';
  private static final char ESCAPE = '\\';
  private static final CsvOption DEFAULT_OPTIONS = new CsvOption(-1, false, false);
  private static final String CSV_FORMAT_ERROR = "csv_format_error";

  private final char separator;

  public CsvParser() {
    this(',');
  }

  public CsvParser(char separator) {
    super();
    this.separator = separator;
  }

  @Nonnull
  public List<String> readLine(@Nonnull final CharSequence line) {
    return readLine(line, DEFAULT_OPTIONS.expectedColumns());
  }

  @Nonnull
  public List<String> readLine(@Nonnull final CharSequence line, final int expectedColumns) {
    return readLine(line, expectedColumns, error -> {
      throw new InvalidArgumentException(error);
    }, 1);
  }

  @Nonnull
  public List<List<String>> readStream(@Nonnull final InputStream stream) {
    return readStream(stream, DEFAULT_OPTIONS);
  }

  @Nonnull
  public List<List<String>> readStream(@Nonnull final InputStream stream, @Nonnull final CsvOption options) {
    ImmutableList.Builder<Message> errors = ImmutableList.builder();
    List<List<String>> rows;
    try (stream) {
      AtomicInteger records = new AtomicInteger();
      Consumer<Message> errorHandler;
      if (options.collectErrors()) {
        errorHandler = errors::add;
      } else {
        errorHandler = error -> {
          throw new InvalidArgumentException(error);
        };
      }
      rows = Loop.mapThenFilter(
          IoSuppliers.from(stream).readLines(),
          line -> {
            int record = records.incrementAndGet();
            if (options.skipHeader() && record == 1) {
              return null;
            }
            return readLine(line, options.expectedColumns(), errorHandler, record);
          },
          Objects::nonNull,
          EnumFlags.empty()
      );
    } catch (IOException e) {
      throw new IoStreamException(SimpleMessage.of("Error reading CSV file", e));
    }
    List<Message> error = errors.build();
    if (error.isEmpty()) {
      return rows;
    }
    throw new InvalidArgumentException(UserMessage.of(
        CSV_FORMAT_ERROR,
        "CSV contains invalid entries:\n  - {}",
        Joiner.on("\n  - ").join((Iterable<? extends Object>) Loop.map(error, Message::message))
    ));
  }

  @Nonnull
  private List<String> readLine(
      @Nonnull final CharSequence line,
      @Nonnull final int expectedColumns,
      @Nonnull final Consumer<? super Message> errorHandler,
      final int record
  ) {
    List<String> columns = split(line);
    Check.that(expectedColumns <= 0 || columns.size() == expectedColumns)
        .otherwiseHandle(
            () -> UserMessage.of(
                CSV_FORMAT_ERROR,
                "CSV record at line {} doesn't have the expected ({}) number of columns: {}",
                record,
                expectedColumns,
                columns.size()
            ),
            errorHandler
        );
    return columns;
  }

  private List<String> split(final CharSequence line) {
    ImmutableList.Builder<String> columns = ImmutableList.builder();
    boolean quoted = false;
    char previous = ' ';
    StringBuilder column = new StringBuilder();
    for (int i = 0; i < line.length(); i++) {
      char c = line.charAt(i);
      if (c != QUOTE && previous == ESCAPE) {
        column.append(previous);
      }
      if (c == separator && !quoted) {
        columns.add(column.toString());
        column.setLength(0);
      } else if (c == QUOTE && previous != ESCAPE) {
        quoted = !quoted;
      } else if (c != ESCAPE) {
        column.append(c);
      }
      previous = c;
    }
    columns.add(column.toString());
    return columns.build();
  }

  public record CsvOption(int expectedColumns, boolean collectErrors, boolean skipHeader) {}

}
