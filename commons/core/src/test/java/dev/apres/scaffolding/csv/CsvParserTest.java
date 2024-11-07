package dev.apres.scaffolding.csv;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.csv.CsvParser.CsvOption;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.io.IoStreamException;
import dev.apres.scaffolding.test.BaseTest;

class CsvParserTest extends BaseTest {

  private CsvParser parser;

  @BeforeEach
  void beforeEach() throws Exception {
    parser = new CsvParser();
  }

  @Test
  void testParseFile() throws Exception {
    List<List<String>> entries = parser.readStream(new ByteArrayInputStream("""
                                                                            a,1,b
                                                                            c,2,d
                                                                            e,3,f
                                                                            """.getBytes(StandardCharsets.UTF_8)));
    Truth.assertThat(entries).containsExactly(
        List.of("a", "1", "b"),
        List.of("c", "2", "d"),
        List.of("e", "3", "f")
    );
  }

  @Test
  void testParseFileWithUtf8Chars() throws Exception {
    List<List<String>> entries = parser.readStream(new ByteArrayInputStream("""
                                                                            Arabic,بعض النصوص بلغات مختلفة
                                                                            Japanese,異なる言語のテキスト
                                                                            Chinese,一些不同语言的文本
                                                                            """.getBytes(StandardCharsets.UTF_8)));
    Truth.assertThat(entries).containsExactly(
        List.of("Arabic", "بعض النصوص بلغات مختلفة"),
        List.of("Japanese", "異なる言語のテキスト"),
        List.of("Chinese", "一些不同语言的文本")
    );
  }

  @Test
  void testParseFileSkipHeader() throws Exception {
    List<List<String>> entries = parser.readStream(
        new ByteArrayInputStream(
            """
            col1,col2,col3
            a,1,b
            c,2,d
            e,3,f
            """.getBytes(StandardCharsets.UTF_8)),
        new CsvOption(-1, false, true)
    );
    Truth.assertThat(entries).containsExactly(
        List.of("a", "1", "b"),
        List.of("c", "2", "d"),
        List.of("e", "3", "f")
    );
  }

  @Test
  void testParseFileIoException() throws Exception {
    Assertions.assertThrows(IoStreamException.class, () -> parser.readStream(new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8)) {
      @Override
      public void close() throws IOException {
        throw new IOException("error");
      }
    }));
  }

  @Test
  void testParseLine() throws Exception {
    List<String> entries = parser.readLine("a,b,c");
    Truth.assertThat(entries).containsExactly("a", "b", "c");
  }

  @Test
  void testParseLineExtraComma() throws Exception {
    List<String> entries = parser.readLine("a,b,c,");
    Truth.assertThat(entries).containsExactly("a", "b", "c", "");
  }

  @Test
  void testParseLineWithQuotes() throws Exception {
    List<String> entries = parser.readLine("a,b\\\"c,d");
    Truth.assertThat(entries).containsExactly("a", "b\"c", "d");
  }

  @Test
  void testParseLineQuotedColumns() throws Exception {
    List<String> entries = parser.readLine("""
                                           "a","b","c"\
                                           """);
    Truth.assertThat(entries).containsExactly("a", "b", "c");
  }

  @Test
  void testParseLineQuotedColumnsWithEscapedQuote() throws Exception {
    List<String> entries = parser.readLine("""
                                           "a","b\\"c","d"\
                                           """);
    Truth.assertThat(entries).containsExactly("a", "b\"c", "d");
  }

  @Test
  void testParseLineQuotedColumnWithComma() throws Exception {
    List<String> entries = parser.readLine("""
                                           a,"b,c",d\
                                           """);
    Truth.assertThat(entries).containsExactly("a", "b,c", "d");
  }

  @Test
  void testParseLineWithWithEscapedChar() throws Exception {
    List<String> entries = parser.readLine("a,b\\'s,c");
    Truth.assertThat(entries).containsExactly("a", "b\\'s", "c");
  }

  @Test
  void testParseLineCustomSeparator() throws Exception {
    List<String> entries = new CsvParser('|').readLine("a|b|c");
    Truth.assertThat(entries).containsExactly("a", "b", "c");
  }

  @Test
  void testParseLineWithExpectedColumns() throws Exception {
    List<String> entries = parser.readLine("a,b,c", 3);
    Truth.assertThat(entries).containsExactly("a", "b", "c");
  }

  @Test
  void testParseLineWithWrongExpectedColumns() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> parser.readLine("a,b,c", 2));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("CSV record at line 1 doesn't have the expected (2) number of columns: 3");
  }

  @Test
  void testReadStreamWithExpectedColumnsFailFast() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> parser.readStream(
        new ByteArrayInputStream("""
                                 a,1,b
                                 c,2
                                 e,3,f
                                 g,4
                                 """.getBytes(StandardCharsets.UTF_8)),
        new CsvOption(3, false, false)
    ));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("CSV record at line 2 doesn't have the expected (3) number of columns: 2");
  }

  @Test
  void testReadStreamWithExpectedColumnsCollectErrors() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> parser.readStream(
        new ByteArrayInputStream("""
                                 a,1,b
                                 c,2
                                 e,3,f
                                 g
                                 """.getBytes(StandardCharsets.UTF_8)),
        new CsvOption(3, true, false)
    ));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("""
                   CSV contains invalid entries:
                     - CSV record at line 2 doesn't have the expected (3) number of columns: 2
                     - CSV record at line 4 doesn't have the expected (3) number of columns: 1\
                   """);
  }

}
