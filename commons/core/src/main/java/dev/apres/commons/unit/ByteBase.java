package dev.apres.scaffolding.unit;

enum ByteBase {

  BASE2(1024), BASE10(1000);

  private final int base;

  ByteBase(int base) {
    this.base = base;
  }

  int base() {
    return base;
  }

}
