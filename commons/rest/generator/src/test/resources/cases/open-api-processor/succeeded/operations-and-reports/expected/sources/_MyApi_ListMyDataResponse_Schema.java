package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.db.sql.SqlRecord;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;
import java.lang.String;
import java.math.BigDecimal;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;

@Generated({ "dev.apres.scaffolding.rest.generator.test.MyApi", "listMyData", "dev.apres.scaffolding.rest.generator.OpenApiProcessor" })
@Model(modelNamePattern = "_MyApi_ListMyDataResponse_Model")
@SqlRecord
interface _MyApi_ListMyDataResponse_Schema extends PropertyBasedObject<_MyApi_ListMyDataResponse_Schema> {
  @Model.Property(name = "str")
  @Nullable
  String str();

  @Model.Property(name = "num")
  @Nullable
  BigDecimal num();
}
