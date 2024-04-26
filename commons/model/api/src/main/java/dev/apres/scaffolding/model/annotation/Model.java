package dev.apres.scaffolding.model.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import dev.apres.scaffolding.Defaults;

/**
 * Annotation to mark a class representing an immutable mode object.
 *
 * <p>Only interfaces should be annotated with this, where an annotation processor will implement the concrete class.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.CLASS)
public @interface Model {

  /**
   * Defines the visibility of the generated model implementation.
   */
  enum Visibility {
    /**
     * The visibility of the generated implementation will have the same visibility as the interface marked with {@link Model}.
     */
    SAME,
    /**
     * The visibility of the generated implementation will be package-protected.
     */
    PACKAGE
  }

  /**
   * Defines the type of a model property within a class annotated with {@link Model}.
   */
  enum PropertyType {

    /**
     * A standard model property, provided by the user and taking part in the {@link Object#equals(Object)} and {@link Object#hashCode()} contract.
     */
    STANDARD(false),
    /**
     * A computed property from other properties in the object during the object initialization.
     */
    COMPUTED(true),
    /**
     * A lazily-computed property from other properties in the object.
     */
    LAZY(true);

    private final boolean computed;

    PropertyType(boolean computed) {
      this.computed = computed;
    }

    /**
     * Indicates if the property is computed or user-provided.
     *
     * @return {@code true} for {@link #COMPUTED} or {@link #LAZY}, {@code false} for {@link #STANDARD}.
     */
    public boolean computed() {
      return computed;
    }

  }

  /**
   * Defines the deserialization behaviour when a single value is found in place of a list or set.
   */
  enum SingletonBehaviour {

    /**
     * Allows singleton values, and will generate a deserializer to handle them.
     */
    ALLOW(true),
    /**
     * Same behaviour as {@link #ALLOW}, with special treatment for strings where it will be read as a comma-separated list.
     */
    COMMA_SEPARATED(true),
    /**
     * Singleton values will not be allowed and deserialization will fail.
     */
    DENY(false);

    private final boolean allowed;

    SingletonBehaviour(boolean allowed) {
      this.allowed = allowed;
    }

    public boolean allowed() {
      return allowed;
    }
  }

  /**
   * Defines how a property can be used.
   */
  enum PropertyUsage {

    /**
     * Default behaviour for regular properties that can be read and updated.
     */
    READ_WRITE,

    /**
     * Indicates a hash map property used to store any property that is not explicitly defined in the model object.
     *
     * <p>When serializing, the keys in the map will be added to the top-level object, rather than under the name of the map property. When
     * deserializing, any unknown property will be added to the map.
     *
     * <p>Only one property in a model can have this enabled, and it must be a {@code Map<String, Object}.
     */
    ANY,

    /**
     * Indicates that the property cannot be accessed, other than through the regular Java APIs.
     *
     * <p>Specifically, the property will not be accessed through the {@link dev.apres.scaffolding.property.PropertyBasedObject} APIs.
     */
    NONE,

    /**
     * Indicates that the property can only be read, not updated.
     *
     * <p>For model objects implementing {@link dev.apres.scaffolding.property.PropertyBasedObject}, this means that the property will be available
     * through the {@link dev.apres.scaffolding.property.PropertyBasedObject#get(String)} method, but not through
     * {@link dev.apres.scaffolding.property.PropertyBasedObject#with(String, Object)}.
     */
    READ_ONLY

  }

  /**
   * The visibility of the generated implementation.
   */
  Visibility visibility() default Visibility.SAME;

  /**
   * The mask to use for model properties holding data that should be redacted (like passwords and secrets), annotated with {@link Secret}.
   */
  String secretMask() default Defaults.DEFAULT_REDACTED;

  /**
   * Whether the hash should be lazily computed and cached.
   */
  boolean lazyHash() default true;

  /**
   * Whether Jackson annotations should be added to the generated implementation for (de)serialization.
   *
   * <p>Note that if Jackson is not in the classpath, this should be disabled, otherwise the generated classes won't compile. A warning will be
   * shown if Jackson is not found, but classes will still be generated, resulting in a compile error.
   */
  boolean jacksonIntegration() default true;

  /**
   * For implementations of polymorphic types that need to be deserialized, provides the type identifier added to the serialized object, and used to
   * discriminate when deserializing.
   *
   * <p>If one if not provided, the fully qualified name of the class is used.
   */
  String typeIdentifier() default "";

  /**
   * List of properties to ignore when (de)serializing.
   *
   * <p>This should generally not be needed, but allows for tracking properties in the Java model that don't need to be serialized. It would
   * probably be better to create separate models with a common hierarchy, but this can serve the same purpose.
   */
  String[] ignore() default {};

  /**
   * Whether to ignore unknown properties when deserialization.
   *
   * <p>By default unknown properties will fail the deserialization if they are found, unless there is a property marked with
   * {@link PropertyUsage#ANY} as {@code true}. Enabling this will ignore any unknown properties.
   */
  boolean ignoreUnknown() default false;

  /**
   * The pattern to use for the name of the generated model object.
   */
  String modelNamePattern() default "_{}_Model";

  /**
   * Annotation to mark a model property within a class annotated with {@link Model}.
   *
   * <p>This annotation is optional and only needed to define non-default behaviour. For default behaviour, it can be omitted, and all
   * zero-argument methods returning a non-void value will be considered as model property.
   */
  @Target(ElementType.METHOD)
  @Retention(RetentionPolicy.CLASS)
  @interface Property {

    /**
     * The name of the property, if different from the Java name.
     */
    String name() default "";

    /**
     * Aliases for the property.
     */
    String[] alias() default {};

    /**
     * The singular form of the name of the property.
     */
    String singular() default "";

    /**
     * Defines whether a Jackson deserializer should be created to support deserializing a singleton value into the list (or set) this property
     * defines.
     *
     * <p>Defaults to {@link SingletonBehaviour#COMMA_SEPARATED} where single string will be split by comma to create a list. Other types will
     * create a list with a single element.
     *
     * <p>This is only respected if {@link Model#jacksonIntegration()} is enabled.
     */
    SingletonBehaviour singletonBehaviour() default SingletonBehaviour.COMMA_SEPARATED;

    /**
     * The type of property (computed or not).
     */
    PropertyType type() default PropertyType.STANDARD;

    /**
     * Defines how the property can be used, mainly through the {@link dev.apres.scaffolding.property.PropertyBasedObject} APIs.
     */
    PropertyUsage usage() default PropertyUsage.READ_WRITE;

    /**
     * A description of the model property that can be used to generate documentation.
     */
    String description() default "";

    // todo validators? -> generate check automatically?

  }

  /**
   * Indicates a model property holding sensitive data that should not to printed as-is in {@link Object#toString()}.
   */
  @Target(ElementType.METHOD)
  @Retention(RetentionPolicy.CLASS)
  @interface Secret {}

  /**
   * Indicates a Java property that is not a model property and should be ignored when generating the implementation.
   */
  @Target(ElementType.METHOD)
  @Retention(RetentionPolicy.CLASS)
  @interface Ignore {}

  /**
   * Indicates a transient model property, which will not take part in the {@link Object#equals(Object)} and {@link Object#hashCode()} contract, not
   * {@link Object#toString()} and will be ignored for (de)serialization.
   *
   * <p>Note that properties annotated with {@link PropertyType#LAZY} are always considered transient.
   */
  @Target(ElementType.METHOD)
  @Retention(RetentionPolicy.CLASS)
  @interface Transient {}

  /**
   * Identifies the method that should be used as the {@link Object#toString()} implementation.
   *
   * <p>All model configuration used to generate the {@code toString} method will then be ignored, like {@link Secret} or {@link Transient}.
   */
  @Target(ElementType.METHOD)
  @Retention(RetentionPolicy.CLASS)
  @interface ToString {}

  /**
   * Identifies the method that should be used as the {@link Object#equals(Object)} implementation.
   *
   * <p>All model configuration used to generate the {@code equals} method will then be ignored, like {@link Transient}.
   */
  @Target(ElementType.METHOD)
  @Retention(RetentionPolicy.CLASS)
  @interface Equals {}

  /**
   * Identifies the method that should be used as the {@link Object#hashCode()} implementation.
   *
   * <p>All model configuration used to generate the {@code hashCode} method will then be ignored, like {@link Transient}.
   */
  @Target(ElementType.METHOD)
  @Retention(RetentionPolicy.CLASS)
  @interface HashCode {}

  /**
   * Defines a dictionary providing singular form of plural words in the generated implementation.
   *
   * <p>The annotation can be applied to a package to share a dictionary for multiple classes.
   */
  @Target({ ElementType.TYPE, ElementType.PACKAGE })
  @Retention(RetentionPolicy.CLASS)
  @Inherited
  @interface PluralDictionary {

    /**
     * A list of singular to plural form using the {@code singular:plural} pattern.
     */
    String[] value() default {};

  }

}
