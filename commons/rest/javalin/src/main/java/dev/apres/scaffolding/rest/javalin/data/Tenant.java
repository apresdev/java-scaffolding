package dev.apres.scaffolding.rest.javalin.data;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface Tenant extends Owner {

  static Tenant of(@Nonnull final String id) {
    return _Tenant.builder().id(id).build();
  }

}
