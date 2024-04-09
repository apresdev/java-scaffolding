package dev.apres.scaffolding.rest.javalin.data;

import java.util.List;

import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.rest.javalin.data.DataResponse.ApiStatus;
import dev.apres.scaffolding.serde.jackson.yaml.TestYamlSerializable;
import dev.apres.scaffolding.test.BaseTest;

class DataResponseTest extends BaseTest implements TestYamlSerializable<DataResponse<?>>, TestGeneratedModelObject<DataResponse<?>> {

  @Override
  public InstanceWrapper<DataResponse<?>> instances() {
    return new InstanceWrapper<>(
        () -> _DataResponse.builder()
            .status(ApiStatus.success)
            .metadata(_Metadata.builder()
                          .total(12L)
                          .build())
            .data(List.of("a", "b", "c"))
            .build(),
        _DataResponse.builder()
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
