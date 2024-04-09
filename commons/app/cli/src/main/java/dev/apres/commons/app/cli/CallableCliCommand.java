package dev.apres.scaffolding.app.cli;

import java.util.concurrent.Callable;

public interface CallableCliCommand extends CliCommand, Callable<Integer> {}
