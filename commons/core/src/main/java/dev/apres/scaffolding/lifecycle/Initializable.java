package dev.apres.scaffolding.lifecycle;

import dev.apres.scaffolding.sort.Sortable;

/**
 * Denotes a service that can be initialized.
 */
public interface Initializable extends Sortable {

  /**
   * Initializes this instance.
   */
  void init();

  @Override
  default int order() {
    return 0;
  }

}
