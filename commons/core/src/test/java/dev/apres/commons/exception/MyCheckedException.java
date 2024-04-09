package dev.apres.commons.exception;

import dev.apres.commons.message.Message;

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
