package dev.apres.scaffolding.context;

import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.property.Property;

public class AuthContext extends DefaultContextData {

  private static final String AUTH_KEY = "auth";
  private static final String USER_KEY = "user";
  private static final String TENANT_KEY = "tenant";
  private static final String SCHEME_KEY = "scheme";
  private static final String TOKEN_KEY = "token";

  public AuthContext() {
    super(AUTH_KEY);
  }

  public AuthContext(Property prefix) {
    super(prefix);
  }

  public void authenticated(@Nonnull Token token, @Nonnull User user) {
    token(token.scheme(), token.value());
    user(user.id());
    tenant(user.tenant());
  }

  public Optional<String> user() {
    return Optional.ofNullable(get(USER_KEY));
  }

  public void user(@Nonnull String user) {
    set(USER_KEY, user).addToMdc();
  }

  public Optional<String> tenant() {
    return Optional.ofNullable(get(TENANT_KEY));
  }

  public void tenant(@Nullable String tenant) {
    if (tenant != null) {
      set(TENANT_KEY, tenant).addToMdc();
    }
  }

  public Optional<String> token() {
    return Optional.ofNullable(get(TOKEN_KEY));
  }

  public Optional<String> scheme() {
    return Optional.ofNullable(get(SCHEME_KEY));
  }

  public void token(@Nonnull String scheme, @Nonnull String token) {
    set(SCHEME_KEY, scheme);
    set(TOKEN_KEY, token);
  }

  @Override
  protected DefaultContextData newInstance(Property prefix) {
    return new AuthContext(prefix);
  }

  @Nonnull
  public static AuthContext get() {
    return Context.get().getOrCreate(AUTH_KEY, AuthContext::new);
  }

  public record Token(@Nonnull String scheme, @Nonnull String value) {}

  public record User(@Nonnull String id, @Nullable String tenant) {

    public User(@Nonnull String user) {
      this(user, null);
    }

  }

}
