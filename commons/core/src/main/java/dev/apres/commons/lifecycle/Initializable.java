package dev.apres.commons.lifecycle;

import dev.apres.commons.sort.Sortable;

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
