package dev.apres.scaffolding.concurrent;

import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.function.Predicate;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.Defaults;

@Singleton
/* default */ class MxBeanThreadDump implements ThreadDump {

  private final ThreadMXBean mxBean = ManagementFactory.getThreadMXBean();

  @Inject
  /* default */ MxBeanThreadDump() {
    super();
  }

  @Override
  public void dump(OutputStream out, Predicate<? super ThreadInfo> condition) {
    PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, Defaults.DEFAULT_CHARSET));
    ThreadInfo[] threads = mxBean.dumpAllThreads(true, true);
    for (ThreadInfo threadInfo : threads) {
      if (condition.test(threadInfo)) {
        writer.println(threadInfo.toString());
      }
    }
    writer.flush();
  }

}
