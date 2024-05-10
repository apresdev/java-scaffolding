package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.db.sql.SqlRecord;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;
import java.lang.String;
import java.math.BigDecimal;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;

@Generated({ "dev.apres.scaffolding.rest.generator.test.MyApi", "searchMyData", "dev.apres.scaffolding.rest.generator.OpenApiProcessor" })
@Model(modelNamePattern = "_MyApi_SearchMyDataResponse_Model")
@SqlRecord
interface _MyApi_SearchMyDataResponse_Schema extends PropertyBasedObject<_MyApi_SearchMyDataResponse_Schema> {
  @Model.Property(name = "str")
  @Nullable
  String str();

  @Model.Property(name = "num")
  @Nullable
  BigDecimal num();
}
