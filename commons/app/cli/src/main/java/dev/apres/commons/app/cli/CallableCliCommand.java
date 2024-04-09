package dev.apres.commons.app.cli;

import java.util.concurrent.Callable;

public interface CallableCliCommand extends CliCommand, Callable<Integer> {}
