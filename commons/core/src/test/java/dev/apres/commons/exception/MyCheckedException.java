package dev.apres.scaffolding.exception;

import dev.apres.scaffolding.message.Message;

class MyCheckedException extends ParameterizedCheckedException {

  MyCheckedException(Message message) {
    super(message);
  }

  MyCheckedException(Message message, Throwable cause) {
    super(message, cause);
  }

  MyCheckedException(String message) {
    super(message);
  }

  MyCheckedException(String message, Throwable cause) {
    super(message, cause);
  }

}
