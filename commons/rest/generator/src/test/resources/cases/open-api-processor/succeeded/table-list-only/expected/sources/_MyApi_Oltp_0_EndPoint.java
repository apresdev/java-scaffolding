package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table._TableKey;
import dev.apres.scaffolding.rest.generator.test.models.Widget;
import dev.apres.scaffolding.rest.javalin.data.Global;
import dev.apres.scaffolding.rest.javalin.data.TableEndpoint;
import dev.apres.scaffolding.rest.javalin.data._Global;
import io.javalin.http.Context;
import java.lang.Integer;
import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.processing.Generated;
import javax.inject.Inject;
import javax.inject.Singleton;

@Generated({ "dev.apres.scaffolding.rest.generator.source.table.TableOperationsGenerator" })
@Singleton
class _MyApi_Oltp_0_EndPoint extends TableEndpoint {
  @Inject
  _MyApi_Oltp_0_EndPoint() {
    super("oltp");
  }

  /**
   * listWidgets.
   *
   * <p>Invokes the listWidgets operation.</p>
   *
   * @param context the HTTP execution context.
   */
  void listWidgets(@Nonnull final Context context) {

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Extract the collection key.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var collection = _TableKey.builder()
        .addEntity(EntityIdentifier.of(Global.class, _Global.builder().build()))
        .addEntity(EntityIdentifier.of("Parent", context.pathParam("parentId")))
        .build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Extract the optional limit and offset query parameters.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var limit = Optional.ofNullable(context.queryParam("limit")).map(Integer::parseInt).orElse(null);
    final var offset = Optional.ofNullable(context.queryParam("offset")).map(Integer::parseInt).orElse(null);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // List the widgets in the table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    list(context, Widget.class, collection, limit, offset);

  }
}
