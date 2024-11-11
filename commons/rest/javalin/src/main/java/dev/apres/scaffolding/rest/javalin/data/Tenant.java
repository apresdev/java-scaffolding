package dev.apres.scaffolding.rest.javalin.data;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface Tenant extends Owner {

  static Tenant of(@Nonnull final String id) {
    return _Tenant.builder().id(id).build();
  }

  static Tenant of() {
    return of(AuthContext.get().tenant()
                  .orElseThrow(() -> new UnsupportedBranchException("The tenant is not set in the auth context")));
  }

}
