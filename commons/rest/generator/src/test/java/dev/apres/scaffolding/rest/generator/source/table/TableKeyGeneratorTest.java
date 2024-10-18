package dev.apres.scaffolding.rest.generator.source.table;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import com.squareup.javapoet.CodeBlock;
import io.swagger.v3.oas.models.media.Schema;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.TestUtilities;

class TableKeyGeneratorTest implements TestUtilities {

  @Test
  void testGenerateGlobalByDefault() {
    final var expected = CodeBlock.of(
        """
        final var collection = dev.apres.scaffolding.db.table._TableKey.builder()
        .addEntity(dev.apres.scaffolding.db.table.EntityIdentifier.of(dev.apres.scaffolding.rest.javalin.data.Global.class, \
        dev.apres.scaffolding.rest.javalin.data._Global.builder().build()))
        .build()\
        """
    );

    final var output = TableKeyGenerator.generate(
        new Schema(),
        Stream.of(),
        TableKeyGeneratorTest::tenant,
        TableKeyGeneratorTest::user,
        TableKeyGeneratorTest::entity
    );

    Truth.assertThat(output).isEqualTo(expected);
  }

  @Test
  void testGenerateGlobal() {
    final var expected = CodeBlock.of(
        """
        final var collection = dev.apres.scaffolding.db.table._TableKey.builder()
        .addEntity(dev.apres.scaffolding.db.table.EntityIdentifier.of(dev.apres.scaffolding.rest.javalin.data.Global.class, \
        dev.apres.scaffolding.rest.javalin.data._Global.builder().build()))
        .build()\
        """
    );

    final var output = TableKeyGenerator.generate(
        new Schema().extensions(Map.of("x-apres-ownership", "global")),
        Stream.of(),
        TableKeyGeneratorTest::tenant,
        TableKeyGeneratorTest::user,
        TableKeyGeneratorTest::entity
    );

    Truth.assertThat(output).isEqualTo(expected);
  }

  @Test
  void testGenerateTenant() {
    final var expected = CodeBlock.of(
        """
        final var collection = dev.apres.scaffolding.db.table._TableKey.builder()
        .addEntity(dev.apres.scaffolding.db.table.EntityIdentifier.of(dev.apres.scaffolding.rest.javalin.data.Tenant.class, \
        dev.apres.scaffolding.rest.javalin.data._Tenant.builder().id(tenant).build()))
        .build()\
        """
    );

    final var output = TableKeyGenerator.generate(
        new Schema().extensions(Map.of("x-apres-ownership", "tenant")),
        Stream.of(),
        TableKeyGeneratorTest::tenant,
        TableKeyGeneratorTest::user,
        TableKeyGeneratorTest::entity
    );

    Truth.assertThat(output).isEqualTo(expected);
  }

  @Test
  void testGenerateUser() {
    final var expected = CodeBlock.of(
        """
        final var collection = dev.apres.scaffolding.db.table._TableKey.builder()
        .addEntity(dev.apres.scaffolding.db.table.EntityIdentifier.of(dev.apres.scaffolding.rest.javalin.data.Tenant.class, \
        dev.apres.scaffolding.rest.javalin.data._Tenant.builder().id(tenant).build()))
        .addEntity(dev.apres.scaffolding.db.table.EntityIdentifier.of(dev.apres.scaffolding.rest.javalin.data.User.class, \
        dev.apres.scaffolding.rest.javalin.data._User.builder().id(user).build()))
        .build()\
        """
    );

    final var output = TableKeyGenerator.generate(
        new Schema().extensions(Map.of("x-apres-ownership", "user")),
        Stream.of(),
        TableKeyGeneratorTest::tenant,
        TableKeyGeneratorTest::user,
        TableKeyGeneratorTest::entity
    );

    Truth.assertThat(output).isEqualTo(expected);
  }

  @Test
  void testGenerateEntities() {
    final var expected = CodeBlock.of(
        """
        final var collection = dev.apres.scaffolding.db.table._TableKey.builder()
        .addEntity(dev.apres.scaffolding.db.table.EntityIdentifier.of(dev.apres.scaffolding.rest.javalin.data.Tenant.class, \
        dev.apres.scaffolding.rest.javalin.data._Tenant.builder().id(tenant).build()))
        .addEntity(dev.apres.scaffolding.db.table.EntityIdentifier.of(dev.apres.scaffolding.rest.javalin.data.User.class, \
        dev.apres.scaffolding.rest.javalin.data._User.builder().id(user).build()))
        .addEntity(dev.apres.scaffolding.db.table.EntityIdentifier.of("GrandParent", "GrandParent"))
        .addEntity(dev.apres.scaffolding.db.table.EntityIdentifier.of("Parent", "Parent"))
        .build()\
        """
    );

    final var output = TableKeyGenerator.generate(
        new Schema().extensions(Map.of("x-apres-ownership", "user")),
        Stream.of("GrandParent", "Parent"),
        TableKeyGeneratorTest::tenant,
        TableKeyGeneratorTest::user,
        TableKeyGeneratorTest::entity
    );

    Truth.assertThat(output).isEqualTo(expected);
  }

  @Test
  void testGenerateInvalidOwnership() {
    final var cause = assertThrows(InvalidArgumentException.class, () ->
        TableKeyGenerator.generate(
            new Schema().extensions(Map.of("x-apres-ownership", "invalid")),
            Stream.of(),
            TableKeyGeneratorTest::tenant,
            TableKeyGeneratorTest::user,
            TableKeyGeneratorTest::entity
        )
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo("invalid ownership type Unknown");
  }

  private static CodeBlock tenant() {
    return CodeBlock.of("tenant");
  }

  private static CodeBlock user() {
    return CodeBlock.of("user");
  }

  private static CodeBlock entity(@Nonnull final String entity) {
    return CodeBlock.of("$S", entity);
  }

}
