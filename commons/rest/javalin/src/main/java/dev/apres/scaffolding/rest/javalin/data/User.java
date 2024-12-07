package dev.apres.scaffolding.rest.javalin.data;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface User extends Owner {

  static User of() {
    return _User.builder().id(AuthContext.get().user()
                                  .orElseThrow(() -> new UnsupportedBranchException("The user is not set in the auth context"))).build();
  }

}
