package dev.apres.scaffolding.rest.javalin.admin;

import java.net.URLEncoder;
import java.net.http.HttpResponse;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.rest.javalin.TestRest;

class ThreadDumpEndpointTest extends TestRest {

  @Test
  void testThreadDump() throws Exception {
    HttpResponse<String> response = request("v1/thread-dump", stringBody());
    Truth.assertThat(response.statusCode()).isEqualTo(200);
    String dump = response.body();
    Truth.assertThat(dump).containsMatch("\"main\" prio=[0-9]+ Id=[0-9]+ WAITING");
    Truth.assertThat(dump).containsMatch("\"JettyServerThreadPool-[0-9]+\" prio=[0-9]+ Id=[0-9]+ RUNNABLE");
    Truth.assertThat(dump).containsMatch("\"JettyServerThreadPool-[0-9]+\" prio=[0-9]+ Id=[0-9]+ RUNNABLE \\(in native\\)");
    Truth.assertThat(dump).containsMatch("\"JettyServerThreadPool-[0-9]+\" prio=[0-9]+ Id=[0-9]+ TIMED_WAITING on .-*");
  }

  @Test
  void testThreadDumpRunnable() throws Exception {
    HttpResponse<String> response = request("v1/thread-dump?state=runnable", stringBody());
    Truth.assertThat(response.statusCode()).isEqualTo(200);
    String dump = response.body();
    Truth.assertThat(dump).containsMatch("\"JettyServerThreadPool-[0-9]+\" prio=[0-9]+ Id=[0-9]+ RUNNABLE");
    Truth.assertThat(dump).doesNotContainMatch("\"main\" prio=[0-9]+ Id=[0-9]+ WAITING");
  }

  @Test
  void testThreadDumpName() throws Exception {
    HttpResponse<String> response = request("v1/thread-dump?name=main", stringBody());
    Truth.assertThat(response.statusCode()).isEqualTo(200);
    String dump = response.body();
    Truth.assertThat(dump).containsMatch("\"main\" prio=[0-9]+ Id=[0-9]+ WAITING");
    Truth.assertThat(dump).doesNotContainMatch("\"JettyServerThreadPool-[0-9]+\" prio=[0-9]+ Id=[0-9]+ RUNNABLE");
  }

  @Test
  void testThreadDumpPattern() throws Exception {
    String regex = URLEncoder.encode("JettyServerThreadPool-[0-9]+", Defaults.DEFAULT_CHARSET);
    HttpResponse<String> response = request("v1/thread-dump?regex=" + regex, stringBody());
    Truth.assertThat(response.statusCode()).isEqualTo(200);
    String dump = response.body();
    Truth.assertThat(dump).containsMatch("\"JettyServerThreadPool-[0-9]+\" prio=[0-9]+ Id=[0-9]+ RUNNABLE");
    Truth.assertThat(dump).doesNotContainMatch("\"main\" prio=[0-9]+ Id=[0-9]+ WAITING");
  }

  @Test
  void testThreadDumpBadRegex() throws Exception {
    String regex = URLEncoder.encode("([0-9", Defaults.DEFAULT_CHARSET);
    HttpResponse<String> response = request("v1/thread-dump?regex=" + regex, stringBody());
    Truth.assertThat(response.statusCode()).isEqualTo(400);
    Truth.assertThat(response.body())
        .isEqualTo("""
                   {"status":"failure","data":[{"message":"bad-regex","description":\
                   "Invalid regular expression '([0-9': error parsing regexp: missing closing ]: `[0-9`"}]}\
                   """);
  }

}
