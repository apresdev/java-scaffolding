package dev.apres.scaffolding.rest;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

@Model
// todo externalize some of this in HTTP client package
//   create multi-value map with helper methods, deserializer
public interface RestRequest {

  @Nonnull
  String path();

  @Nonnull
  Map<String, List<String>> parameters();

  @Nonnull
  Map<String, List<String>> headers();

}
