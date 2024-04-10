package dev.apres.scaffolding.rest.javalin.data;

import dev.apres.scaffolding.type.ValueType;

public record EndpointParameter(ParameterType type, String name, ValueType value, boolean required) {

  public enum ParameterType {

    PATH, QUERY, HEADER, COOKIE, CONTEXT

  }

}
