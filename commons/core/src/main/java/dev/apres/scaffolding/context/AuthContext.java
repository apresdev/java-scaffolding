package dev.apres.scaffolding.context;

import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.util.Check;

public class AuthContext extends DefaultContextData {

  private static final String AUTH_KEY = "auth";
  private static final String USER_KEY = "user";
  private static final String TENANT_KEY = "tenant";
  private static final String GROUP_KEY = "group";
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

  public Optional<String> group() {
    return Optional.ofNullable(get(GROUP_KEY));
  }

  public void group(@Nullable String group) {
    if (group != null) {
      set(GROUP_KEY, group).addToMdc();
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

  /**
   * Starts an impersonation.
   *
   * @return The impersonation builder.
   */
  public Impersonate impersonate() {
    return new Impersonate();
  }

  /**
   * Starts an impersonation.
   *
   * @return The impersonation builder.
   */
  public ImpersonatedBy impersonatedBy() {
    return new ImpersonatedBy();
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

  /**
   * A helper class used to impersonate users, tenants, and groups.
   */
  public final class Impersonate {

    /**
     * Creates an instance of an Impersonation.
     */
    private Impersonate() {
    }

    /**
     * Impersonates a user.
     *
     * <p>Remembers the current user() in the {@link ImpersonatedBy#USER_KEY} key, then sets {@link AuthContext#USER_KEY} to the
     * impersonated user.
     *
     * @param user The user to impersonate.
     */
    public void user(@Nonnull final String user) {
      Check.notEmpty(user, "user");

      AuthContext.get()
          .user()
          .ifPresent(string -> set(ImpersonatedBy.USER_KEY, string).addToMdc());

      set(USER_KEY, user).addToMdc();
    }

    /**
     * Impersonates a tenant.
     *
     * <p>Remembers the current tenant() in the {@link ImpersonatedBy#TENANT_KEY} key, then sets {@link AuthContext#TENANT_KEY} to the
     * impersonated tenant.
     *
     * @param tenant The tenant to impersonate.
     */
    public void tenant(@Nonnull final String tenant) {
      Check.notEmpty(tenant, "tenant");

      AuthContext.get()
          .tenant()
          .ifPresent(string -> set(ImpersonatedBy.TENANT_KEY, string).addToMdc());

      set(TENANT_KEY, tenant).addToMdc();
    }

    /**
     * Impersonates a group.
     *
     * <p>Remembers the current group() in the {@link ImpersonatedBy#GROUP_KEY} key, then sets {@link AuthContext#GROUP_KEY} to the
     * impersonated group.
     *
     * @param group The group to impersonate.
     */
    public void group(@Nonnull final String group) {
      Check.notEmpty(group, "group");

      AuthContext.get()
          .group()
          .ifPresent(string -> set(ImpersonatedBy.GROUP_KEY, string).addToMdc());

      set(GROUP_KEY, group).addToMdc();
    }

  }

  /**
   * A helper class used to retrieve the original user, tenant, or group when impersonation is in use.
   */
  public final class ImpersonatedBy {

    // Impersonation keys.
    private static final String USER_KEY = "impersonatedBy.user";
    private static final String TENANT_KEY = "impersonatedBy.tenant";
    private static final String GROUP_KEY = "impersonatedBy.group";

    /**
     * Creates an instance of an Impersonation.
     */
    private ImpersonatedBy() {
    }

    /**
     * Returns the actual user performing impersonation, if the user is impersonating another user.
     *
     * @return The actual user performing impersonation, if the user is impersonating another user.
     */
    public Optional<String> user() {
      return Optional.ofNullable(get(ImpersonatedBy.USER_KEY));
    }

    /**
     * Returns the actual user's tenant performing impersonation, if the user is impersonating another user.
     *
     * @return The actual user's tenant, if the user is impersonating another user.
     */
    public Optional<String> tenant() {
      return Optional.ofNullable(get(ImpersonatedBy.TENANT_KEY));
    }

    /**
     * Returns the actual user's group performing impersonation, if the user is impersonating another user.
     *
     * @return The actual user's group, if the user is impersonating another user.
     */
    public Optional<String> group() {
      return Optional.ofNullable(get(ImpersonatedBy.GROUP_KEY));
    }

  }

}
