package dev.apres.scaffolding.db.table;

import java.util.stream.Stream;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface TableListResponse<T> {

  int count();

  @Nonnull
  Stream<T> data();

}
