package dev.apres.scaffolding.concurrent;

import java.io.OutputStream;
import java.lang.management.ThreadInfo;
import java.util.List;
import java.util.function.Predicate;

import com.google.re2j.Pattern;

import dev.apres.scaffolding.util.Firsts;

public interface ThreadDump {

  void dump(OutputStream out, Predicate<? super ThreadInfo> condition);

  default void dump(OutputStream out) {
    dump(out, ti -> true);
  }

  default void dumpByName(OutputStream out, String... names) {
    dumpByName(out, List.of(names));
  }

  default void dumpByName(OutputStream out, Iterable<String> names) {
    dump(out, ti -> Firsts.matching(name -> name.equals(ti.getThreadName()), names).isPresent());
  }

  default void dumpByNamePattern(OutputStream out, Pattern pattern) {
    dump(out, ti -> pattern.matches(ti.getThreadName()));
  }

  default void dumpByState(OutputStream out, Thread.State... states) {
    dumpByState(out, List.of(states));
  }

  default void dumpByState(OutputStream out, Iterable<Thread.State> states) {
    dump(out, ti -> Firsts.matching(state -> state == ti.getThreadState(), states).isPresent());
  }

}
