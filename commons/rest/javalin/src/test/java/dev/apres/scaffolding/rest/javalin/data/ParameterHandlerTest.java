package dev.apres.scaffolding.rest.javalin.data;

import com.google.common.truth.Truth;
import io.javalin.http.Context;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.rest.javalin.data.ParameterHandler.RequestWrapper;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class ParameterHandlerTest extends BaseTest implements TestUtilities {

  @Mock
  private Context context;

  private RequestWrapper wrapper;

  @BeforeEach
  void beforeEach() throws Exception {
    wrapper = new RequestWrapper(context);
  }

  @Test
  void testGetTopLevel() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> wrapper.getTopLevel("any"));
  }

  @Test
  void testWithTopLevel() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> wrapper.withTopLevel("any", "value"));
  }

  @Test
  void testPropertyNames() throws Exception {
    Truth.assertThat(wrapper.propertyNames()).containsExactly("body", "path", "query", "header", "cookie");
  }

}
