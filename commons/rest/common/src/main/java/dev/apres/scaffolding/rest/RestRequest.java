package dev.apres.scaffolding.rest;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.http.HttpHeaders;
import dev.apres.scaffolding.http.HttpMethod;
import dev.apres.scaffolding.http.HttpQueryStringParameters;
import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface RestRequest {

  @Nonnull
  String path();

  @Nonnull
  default HttpMethod method() {
    return HttpMethod.GET;
  }

  @Nonnull
  default HttpQueryStringParameters parameters() {
    return HttpQueryStringParameters.EMPTY;
  }

  @Nonnull
  default HttpHeaders headers() {
    return HttpHeaders.EMPTY;
  }

}
