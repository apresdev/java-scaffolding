package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.rest.javalin.data.QueryEndpoint;
import dev.apres.scaffolding.util.Resources;
import io.javalin.http.Context;
import java.lang.Override;
import javax.annotation.processing.Generated;
import javax.inject.Inject;
import javax.inject.Singleton;

@Generated(
    {
        "dev.apres.scaffolding.rest.generator.test.MyApi",
        "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
    }
)
@Singleton
class _MyApi_Endpoint extends QueryEndpoint {

  @Inject
  _MyApi_Endpoint() {
    super();
  }

  @Override
  protected InputStreamSupplier queries() {
    return IoSuppliers.from(Resources.find("test-operations.yaml").get());
  }

  void listMyData(Context context) {
    execute(context, "listMyData", QueryEndpoint.Type.LIST, _MyApi_ListMyDataResponse_Schema_SqlRecordBuilder::buildByName);
  }

  void searchMyData(Context context) {
    execute(context, "searchMyData", QueryEndpoint.Type.LIST, _MyApi_SearchMyDataResponse_Schema_SqlRecordBuilder::buildByName);
  }

  void getMyData(Context context) {
    execute(context, "getMyData", QueryEndpoint.Type.GET, _MyApi_GetMyDataResponse_Schema_SqlRecordBuilder::buildByName);
  }

}
