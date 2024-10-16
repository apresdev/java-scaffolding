package dev.apres.scaffolding.db.table.filters;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.filters.LogicalExpression.Operators;
import dev.apres.scaffolding.util.Check;

/**
 * A utility class for building {@link ConditionalExpression}s.
 */
@SuppressWarnings({ "PMD.TooManyMethods" })
public final class Expressions {

  public static final String ARG_RHS = "rhs";
  public static final String ARG_LHS = "lhs";
  public static final String ARG_SUBSTR = "substr";
  public static final String ARG_EXPRESSION = "expression";
  public static final String ARG_EXPRESSIONS = "expressions";
  public static final String ARG_VALUES = "values";
  public static final String ARG_UPPER = "upper";
  public static final String ARG_LOWER = "lower";
  public static final String ARG_TARGET = "target";
  public static final String ARG_VALUE = "value";
  public static final String ARG_PATH = "path";

  /**
   * Hide the constructor of this utility class.
   */
  private Expressions() {
    throw new AssertionError();
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Operands.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  public static Attribute attribute(@Nonnull final String path) {

    Check.notEmpty(path, ARG_PATH);

    return _Attribute.builder()
        .path(path)
        .build();

  }

  public static Constant<String> constant(@Nonnull final String value) {
    return anyConstant(value);
  }

  public static Constant<Number> constant(@Nonnull final Number value) {
    return anyConstant(value);
  }

  public static Constant<Boolean> constant(@Nonnull final Boolean value) {
    return anyConstant(value);
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Between.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  public static Between between(
      @Nonnull final Operand target,
      @Nonnull final Operand lower,
      @Nonnull final Operand upper
  ) {

    Check.notNull(target, ARG_TARGET);
    Check.notNull(lower, ARG_LOWER);
    Check.notNull(upper, ARG_UPPER);

    return _Between.builder()
        .target(target)
        .lower(lower)
        .upper(upper)
        .build();
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // In.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  public static <T> In in(@Nonnull final Operand target, @Nonnull final List<T> values) {

    Check.notNull(target, ARG_TARGET);
    Check.notEmpty(values, ARG_VALUES);

    return _In.builder()
        .target(target)
        .values(values.stream().map(Expressions::anyConstant).toList())
        .build();
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Comparators.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  public static Comparator eq(@Nonnull final Operand lhs, @Nonnull final Operand rhs) {
    return comparator(lhs, "eq", rhs);
  }

  public static Comparator neq(@Nonnull final Operand lhs, @Nonnull final Operand rhs) {
    return comparator(lhs, "neq", rhs);
  }

  public static Comparator gt(@Nonnull final Operand lhs, @Nonnull final Operand rhs) {
    return comparator(lhs, "gt", rhs);
  }

  public static Comparator gte(@Nonnull final Operand lhs, @Nonnull final Operand rhs) {
    return comparator(lhs, "gte", rhs);
  }

  public static Comparator lt(@Nonnull final Operand lhs, @Nonnull final Operand rhs) {
    return comparator(lhs, "lt", rhs);
  }

  public static Comparator lte(@Nonnull final Operand lhs, @Nonnull final Operand rhs) {
    return comparator(lhs, "lte", rhs);
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Functions.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  public static LogicalExpression and(@Nonnull final Iterable<ConditionalExpression> expressions) {
    Check.notEmpty(expressions, ARG_EXPRESSIONS);

    return _LogicalExpression.builder()
        .operator(Operators.AND.name())
        .expressions(expressions)
        .build();
  }

  public static LogicalExpression and(@Nonnull final ConditionalExpression... expressions) {
    Check.notEmpty(expressions, ARG_EXPRESSIONS);
    return and(List.of(expressions));
  }

  public static LogicalExpression or(@Nonnull final Iterable<ConditionalExpression> expressions) {
    Check.notEmpty(expressions, ARG_EXPRESSIONS);

    return _LogicalExpression.builder()
        .operator(Operators.OR.name())
        .expressions(expressions)
        .build();
  }

  public static LogicalExpression or(@Nonnull final ConditionalExpression... expressions) {
    Check.notEmpty(expressions, ARG_EXPRESSIONS);

    return or(List.of(expressions));
  }

  public static LogicalExpression not(@Nonnull final ConditionalExpression expression) {
    Check.notNull(expression, ARG_EXPRESSION);

    return _LogicalExpression.builder()
        .operator(Operators.NOT.name())
        .expressions(List.of(expression))
        .build();
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Functions.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  public static Contains contains(@Nonnull final Attribute path, @Nonnull final String value) {
    return contains(path, constant(value));

  }

  public static Contains contains(@Nonnull final Attribute path, @Nonnull final Number value) {
    return contains(path, constant(value));
  }

  public static Contains contains(@Nonnull final Attribute path, @Nonnull final Boolean value) {
    return contains(path, constant(value));
  }

  public static AttributeExists attributeExists(@Nonnull final String path) {
    return attributeExists(attribute(path));
  }

  public static AttributeExists attributeExists(@Nonnull final Attribute path) {

    Check.notNull(path, ARG_PATH);

    return _AttributeExists.builder()
        .path(path)
        .build();

  }

  public static AttributeNotExists attributeNotExists(@Nonnull final String path) {
    return attributeNotExists(attribute(path));
  }

  public static AttributeNotExists attributeNotExists(@Nonnull final Attribute path) {

    Check.notNull(path, ARG_PATH);

    return _AttributeNotExists.builder()
        .path(path)
        .build();

  }

  public static StartsWith startsWith(@Nonnull final Attribute path, @Nonnull final String substr) {

    Check.notNull(path, ARG_PATH);
    Check.notEmpty(substr, ARG_SUBSTR);

    return _StartsWith.builder()
        .path(path)
        .substr(constant(substr))
        .build();

  }

  private static <T> Constant<T> anyConstant(@Nonnull final T value) {

    Check.notNull(value, ARG_VALUE);

    return _Constant.<T>builder()
        .value(value)
        .build();

  }

  private static Contains contains(@Nonnull final Attribute path, @Nonnull final Operand value) {

    Check.notNull(path, ARG_PATH);
    Check.notNull(value, ARG_VALUE);

    return _Contains.builder()
        .path(path)
        .value(value)
        .build();

  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Helpers.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  private static Comparator comparator(@Nonnull final Operand lhs, @Nonnull final String operator, @Nonnull final Operand rhs) {

    Check.notNull(lhs, ARG_LHS);
    Check.notNull(rhs, ARG_RHS);

    return _Comparator.builder()
        .lhs(lhs)
        .operator(operator)
        .rhs(rhs)
        .build();

  }

}

