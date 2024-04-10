package dev.apres.scaffolding.immutable;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.immutables.value.Value.Style;

/**
 * Re-usable style for Immutable model objects for consistent naming.
 */
@Target({ ElementType.TYPE, ElementType.PACKAGE })
@Retention(RetentionPolicy.CLASS)
@Style(
    typeImmutable = "_*",
    get = {},
    set = "with*",
    defaultAsDefault = true,
    depluralize = true
)
public @interface ModelStyle {}
