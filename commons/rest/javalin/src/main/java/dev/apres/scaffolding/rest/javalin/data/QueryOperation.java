package dev.apres.scaffolding.rest.javalin.data;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.immutables.value.Value;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.util.Check;

@Model
public interface QueryOperation {

  @Nullable
  String projections();

  @Nonnull
  String query();

  @Nullable
  String count();

  @Nullable
  String paging();

  @Value.Check
  default void validate() {
    Check.that(projections() != null || count() != null)
        .otherwise(() -> SimpleMessage.of("A query operation should either explicitly define the query to count records, "
                                          + "or externalize the projections"));
  }

}
