package dev.apres.scaffolding.rest;

import java.util.List;

import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.rest.RestResponse.ApiStatus;
import dev.apres.scaffolding.serde.jackson.yaml.TestYamlSerializable;
import dev.apres.scaffolding.test.BaseTest;

class RestResponseTest extends BaseTest implements TestYamlSerializable<RestResponse<?>>, TestGeneratedModelObject<RestResponse<?>> {

  @Override
  public InstanceWrapper<RestResponse<?>> instances() {
    return new InstanceWrapper<>(
        () -> _RestResponse.builder()
            .status(ApiStatus.success)
            .metadata(_Metadata.builder()
                          .total(12L)
                          .build())
            .data(List.of("a", "b", "c"))
            .build(),
        _RestResponse.builder()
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
