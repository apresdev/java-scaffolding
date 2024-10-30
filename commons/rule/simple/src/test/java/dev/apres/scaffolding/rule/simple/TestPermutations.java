package dev.apres.scaffolding.rule.simple;

import java.util.Set;

import dev.apres.scaffolding.rule.Facts;

public interface TestPermutations<F extends Facts> {

  Set<F> allPermutations();

}
