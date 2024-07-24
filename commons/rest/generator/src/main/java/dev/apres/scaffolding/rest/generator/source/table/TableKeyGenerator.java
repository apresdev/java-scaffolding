package dev.apres.scaffolding.rest.generator.source.table;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.collect.Lists;
import com.squareup.javapoet.CodeBlock;
import io.swagger.v3.oas.models.media.Schema;

import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table._TableKey;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.ApresOpenApiExtensions;
import dev.apres.scaffolding.rest.generator.ApresOpenApiExtensions.OwnershipType;
import dev.apres.scaffolding.rest.javalin.data.Global;
import dev.apres.scaffolding.rest.javalin.data.Tenant;
import dev.apres.scaffolding.rest.javalin.data.User;
import dev.apres.scaffolding.rest.javalin.data._Global;
import dev.apres.scaffolding.rest.javalin.data._Tenant;
import dev.apres.scaffolding.rest.javalin.data._User;
import dev.apres.scaffolding.util.CaseFormats;

@SuppressWarnings({ "PMD.AvoidDuplicateLiterals" })
public final class TableKeyGenerator {

  /**
   * Hide the constructor of this utility class.
   */
  private TableKeyGenerator() {
    throw new AssertionError();
  }

  @SuppressWarnings({ "unchecked", "rawtypes" })
  public static CodeBlock generate(
      @Nonnull final Schema schema,
      @Nonnull final Stream<String> entities,
      @Nonnull final Supplier<CodeBlock> tenantSource,
      @Nonnull final Supplier<CodeBlock> userSource,
      @Nonnull final Function<String, CodeBlock> entityIdSource
  ) {

    final List<CodeBlock> codeBlocks = Lists.newArrayList(
        CodeBlock.of("final var collection = $T.builder()", _TableKey.class)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // First, add all ownership entity identifiers.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var ownershipType = ApresOpenApiExtensions.ownershipType(schema);
    if (OwnershipType.GLOBAL.equals(ownershipType)) {
      codeBlocks.add(CodeBlock.of("addEntity($L)", global()));
    } else if (OwnershipType.TENANT.equals(ownershipType)) {
      codeBlocks.add(CodeBlock.of("addEntity($L)", tenant(tenantSource)));
    } else if (OwnershipType.USER.equals(ownershipType)) {
      codeBlocks.add(CodeBlock.of("addEntity($L)", tenant(tenantSource)));
      codeBlocks.add(CodeBlock.of("addEntity($L)", user(userSource)));
    } else {
      throw new InvalidArgumentException(
          Messages.format("invalid ownership type")
      );
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Next, add all ancestral entity identifiers.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    entities.forEach(name -> codeBlocks.add(CodeBlock.of("addEntity($L)", entity(name, entityIdSource))));

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Finally, finish building the table key and return the method builder.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    codeBlocks.add(CodeBlock.of("build()"));

    return codeBlocks.stream()
        .collect(CodeBlock.joining("\n."));
  }

  private static CodeBlock global() {
    return CodeBlock.of(
        "$T.of($T.class, $T.builder().build())",
        EntityIdentifier.class,
        Global.class, _Global.class
    );
  }

  private static CodeBlock tenant(
      @Nonnull final Supplier<CodeBlock> tenantSource
  ) {
    return CodeBlock.of(
        "$T.of($T.class, $T.builder().id($L).build())",
        EntityIdentifier.class,
        Tenant.class, _Tenant.class,
        tenantSource.get()
    );
  }

  private static CodeBlock user(
      @Nonnull final Supplier<CodeBlock> userSource
  ) {
    return CodeBlock.of(
        "$T.of($T.class, $T.builder().id($L).build())",
        EntityIdentifier.class,
        User.class, _User.class,
        userSource.get()
    );
  }

  private static CodeBlock entity(
      @Nonnull final String entity,
      @Nonnull final Function<String, CodeBlock> entityIdSource
  ) {

    // Note, I'm using the string name for the entity, and not the class as the parent entity may not be a mutable entity and as such we may not
    // have a model generated for the parent.
    return CodeBlock.of(
        "$T.of($S, $L)",
        EntityIdentifier.class,
        CaseFormats.toPascalCase(entity),
        entityIdSource.apply(entity)
    );
  }

}
