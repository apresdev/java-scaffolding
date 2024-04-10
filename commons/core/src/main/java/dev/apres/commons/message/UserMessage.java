package dev.apres.scaffolding.message;

import javax.annotation.Nonnull;

import org.immutables.value.Value.Immutable;

import dev.apres.scaffolding.util.Loop;

/**
 * A user facing message with additional technical details for logging/debugging and a code for reference.
 */
@Immutable
public interface UserMessage extends ParameterizedMessage {

  /**
   * The message code uniquely identifying the branch of code responsible for the message (error).
   *
   * @return the message code
   */
  @Nonnull
  String code();

  /**
   * The technical details of the message, not meant to be surfaced to the user.
   *
   * @return the detailed message
   */
  @Nonnull
  default Message details() {
    return _SimpleMessage.builder()
        .from(this)
        .build();
  }

  /**
   * Creates a new user message with any technical details.
   */
  static UserMessage of(String code, String pattern, Object... parameters) {
    return _UserMessage.builder()
        .code(code)
        .pattern(pattern)
        .parameters(Loop.map(parameters, Messages::nonNull))
        .build();
  }

  /**
   * Creates a new user message from the provided reason and technical details.
   *
   * @param code the error code
   * @param details the technical details
   * @param reason the user-friendly error message
   */
  static UserMessage of(String code, Message details, Message reason) {
    return _UserMessage.builder()
        .from(reason)
        .code(code)
        .details(details)
        .build();
  }

  /**
   * Creates a new user message with the given pattern and parameters, and the technical details.
   */
  static UserMessage of(String code, Message details, String pattern, Object... parameters) {
    return _UserMessage.builder()
        .code(code)
        .details(details)
        .pattern(pattern)
        .parameters(Loop.map(parameters, Messages::nonNull))
        .build();
  }

}
