package dev.apres.scaffolding.rest.javalin;

import java.util.List;

import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.rest.javalin.ApiResponse.ApiStatus;
import dev.apres.scaffolding.serde.jackson.yaml.TestYamlSerializable;
import dev.apres.scaffolding.test.BaseTest;

class ApiResponseTest extends BaseTest implements TestYamlSerializable<ApiResponse<?>>, TestGeneratedModelObject<ApiResponse<?>> {

  @Override
  public InstanceWrapper<ApiResponse<?>> instances() {
    return new InstanceWrapper<>(
        () -> _ApiResponse.builder()
            .status(ApiStatus.success)
            .metadata(_Metadata.builder()
                          .total(12L)
                          .build())
            .data(List.of("a", "b", "c"))
            .build(),
        _ApiResponse.builder()
            .status(ApiStatus.failure)
            .data("error")
            .build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           status: success
           metadata:
             total: 12
           data:
             - a
             - b
             - c
           """;
  }

}
