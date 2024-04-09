package dev.apres.commons.rest.javalin.data;

import dev.apres.commons.type.ValueType;

public record EndpointParameter(ParameterType type, String name, ValueType value, boolean required) {

  public enum ParameterType {

    PATH, QUERY, HEADER, COOKIE, CONTEXT

  }

}
