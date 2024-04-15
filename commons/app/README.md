# App

## Bootstrap

The bootstrap module is meant to provide a common way to bootstrap applications, provided they follow common practices.

This is all that should be required to bootstrap an application:

```java
public class MyApp {

  public static void main(String[] args) {
    MyAppComponent component = Bootstrap.start(DaggerMyApp_MyAppComponent::create);
    // do something with the component
  }

  @Module(includes = BootstrapModule.class)
  interface MyAppModule {

    @Provides
    @Singleton
    static Class<? extends AppConfig> provideAppConfigClass() {
      return MyConfig.class;
    }

  }

  @Singleton
  @Component(modules = MyAppModule.class)
  interface MyAppComponent extends BootstrapComponent {

    // declare services that need to be accessed from the component

  }

}
```

This will:

* redirect `java.util.logging` (JUL) logs to SLF4J
* load the Dagger graph
* configure the logging framework (see [logging](../logging/README.md))
* register the [Terminator](../core/README.md#terminator) as a shutdown hook
* load the configuration from the YAML files into the `MyConfig` Java model object provided, see [config](../config/README.md)
* invoke the `init` method on all `Initializable`s registered in the Dagger graph. For instance if there is an HTTP server in the Dagger graph, it
  should be bound into the `Initializable` set, so that it is started by this bootstrap logic. Given that `Initializable` extends `Sortable`, the
  order in which things are initialized can be controlled if needed.

TODO: opentelemetry

### Code generators

To help generate the right Dagger component and modules, the `app.generator` maven module can be added to the compile classpath, which will generate a
Dagger component for interfaces annotated with [`App`](bootstrap/src/main/java/dev.apres.scaffolding/app/bootstrap/App.java).

The above example can then be simplified to:

```java
public class App {

  public static void main(String[] args) {
    AppComponent component = Bootstrap.start(DaggerApp_AppComponent::create);
    // do something with the component
  }

  @App(config = MyConfig.class)
  interface AppComponent extends BootstrapComponent {

    // declare services that need to be accessed from the component

  }

}
```

Additional modules can be specified with the `modules` member of the `App` annotation.

Any nested config withing the `AppConfig` will also be available to inject, as the code generator creates a module exposing all `Config` objects.

The `@App.Config` annotation can be used on the `AppConfig` object, when the generated Dagger component may not be good enough, to still benefit from
the generated Dagger module for the configuration.
