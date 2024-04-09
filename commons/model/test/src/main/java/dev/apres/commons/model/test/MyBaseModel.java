package dev.apres.scaffolding.model.test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;

@SuppressWarnings("PMD.MethodNamingConventions")
public interface MyBaseModel {

  // CHECKSTYLE.OFF: MethodName
  @Nonnull
  String _string();

  boolean _boolean();

  char _char();

  byte _byte();

  short _short();

  int _int();

  long _long();

  float _float();

  double _double();

  @Nonnull
  List<String> _list();

  @Nonnull
  Set<String> _set();

  @Nonnull
  Map<String, Object> _map();
  // CHECKSTYLE.ON: MethodName

}
