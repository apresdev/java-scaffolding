package dev.apres.scaffolding.rest.javalin.admin;

import java.lang.Thread.State;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.base.Ascii;
import com.google.re2j.Pattern;
import com.google.re2j.PatternSyntaxException;
import io.javalin.http.Context;

import dev.apres.scaffolding.concurrent.ThreadDump;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestStatus;
import dev.apres.scaffolding.util.Loop;

@Singleton
/* default */ class ThreadDumpEndpoint extends LogAwareSingleton {

  private static final String STATE_PARAM = "state";
  private static final String NAME_PARAM = "name";
  private static final String REGEX_PARAM = "regex";
  private static final String BAD_REGEX = "bad-regex";

  private final ThreadDump threadDump;

  @Inject
  /* default */ ThreadDumpEndpoint(ThreadDump threadDump) {
    super();
    this.threadDump = threadDump;
  }

  /* default */ void threadDump(Context context) {
    String regex = context.queryParam(REGEX_PARAM);
    if (regex != null) {
      Pattern pattern;
      try {
        pattern = Pattern.compile(regex);
      } catch (PatternSyntaxException e) {
        throw new RestException(
            RestStatus.BAD_REQUEST,
            UserMessage.of(BAD_REGEX, "Invalid regular expression '{}': {}", regex, e.getMessage()), e
        );
      }
      threadDump.dumpByNamePattern(context.outputStream(), pattern);
      return;
    }
    List<String> names = context.queryParams(NAME_PARAM);
    if (!names.isEmpty()) {
      threadDump.dumpByName(context.outputStream(), names);
      return;
    }
    List<State> states = Loop.map(context.queryParams(STATE_PARAM), state -> Thread.State.valueOf(Ascii.toUpperCase(state)));
    if (!states.isEmpty()) {
      threadDump.dumpByState(context.outputStream(), states);
      return;
    }
    threadDump.dump(context.outputStream());
  }

}
