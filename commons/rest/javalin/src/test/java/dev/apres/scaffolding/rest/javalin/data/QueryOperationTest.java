package dev.apres.scaffolding.rest.javalin.data;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class QueryOperationTest extends BaseTest {

  @Test
  void testNullProjectionAndCount() throws Exception {
    Assertions.assertThrows(InvalidArgumentException.class, () -> _QueryOperation.builder()
        .query("query")
        .build());
  }

}
