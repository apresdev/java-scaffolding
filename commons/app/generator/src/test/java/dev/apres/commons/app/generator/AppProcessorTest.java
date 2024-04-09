package dev.apres.scaffolding.app.generator;

import java.util.List;
import javax.tools.JavaFileObject;

import com.google.testing.compile.CompileTester;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.generator.annotproc.TestAnnotationProcessor;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.test.BaseTest;

class AppProcessorTest extends BaseTest implements TestAnnotationProcessor {

  @Test
  void testAppNotInterface() throws Exception {
    compile(javaFile(
        "MyAppComponent",
        """
        package dev.apres.scaffolding.app.generator.test;

        import dev.apres.scaffolding.app.bootstrap.App;

        @App
        class MyAppComponent {}
        """
    ))
        .failsToCompile()
        .withErrorContaining("App components must be declared as an interface, can't process: "
                             + "dev.apres.scaffolding.app.generator.test.MyAppComponent");
  }

  @Test
  void testConfigNotInterface() throws Exception {
    compile(javaFile(
        "MyConfig",
        """
        package dev.apres.scaffolding.app.generator.test;

        import dev.apres.scaffolding.app.bootstrap.App;

        @App.Config
        class MyConfig extends AppConfig {}
        """
    ))
        .failsToCompile()
        .withErrorContaining("App Configs must be declared as an interface extending AppConfig, can't process: "
                             + "dev.apres.scaffolding.app.generator.test.MyConfig");
  }

  @Test
  void testConfigNotAppConfig() throws Exception {
    compile(javaFile(
        "MyConfig",
        """
        package dev.apres.scaffolding.app.generator.test;

        import dev.apres.scaffolding.app.bootstrap.App;

        @App.Config
        interface MyConfig {}
        """
    ))
        .failsToCompile()
        .withErrorContaining("App Configs must be declared as an interface extending AppConfig, can't process: "
                             + "dev.apres.scaffolding.app.generator.test.MyConfig");
  }

  @Test
  void testModuleNotAnnotated() throws Exception {
    compile(
        javaFile(
            "MyModule",
            """
            package dev.apres.scaffolding.app.generator.test;

            interface MyModule {}
            """
        ),
        javaFile(
            "MyAppComponent",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;

            @App(modules = { MyModule.class })
            interface MyAppComponent {}
            """
        )
    )
        .failsToCompile()
        .withErrorContaining("dev.apres.scaffolding.app.generator.test.MyModule is not annotated with dagger.Module");
  }

  @Test
  void testDefault() throws Exception {
    compile(javaFile(
        "MyAppComponent",
        """
        package dev.apres.scaffolding.app.generator.test;

        import dev.apres.scaffolding.app.bootstrap.App;

        @App
        interface MyAppComponent {}
        """
    ))
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyAppComponent_App",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dagger.Component;
            import dev.apres.scaffolding.app.bootstrap.BootstrapComponent;
            import dev.apres.scaffolding.app.bootstrap.BootstrapModule;
            import javax.inject.Singleton;

            @Singleton
            @Component(modules = { BootstrapModule.class })
            interface _MyAppComponent_App extends MyAppComponent, BootstrapComponent {}
            """
        ));
  }

  @Test
  void testWithBuilder() throws Exception {
    compile(javaFile(
        "MyAppComponent",
        """
        package dev.apres.scaffolding.app.generator.test;

        import dev.apres.scaffolding.app.bootstrap.App;

        @App
        interface MyAppComponent {

          @App.Builder
          interface MyAppComponentBuilder {
            MyAppComponent build();
          }

        }
        """
    ))
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyAppComponent_App",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dagger.Component;
            import dev.apres.scaffolding.app.bootstrap.BootstrapComponent;
            import dev.apres.scaffolding.app.bootstrap.BootstrapModule;
            import javax.inject.Singleton;

            @Singleton
            @Component(
                modules = { BootstrapModule.class }
            )
            interface _MyAppComponent_App extends MyAppComponent, BootstrapComponent {
              @Component.Builder
              interface _MyAppComponentBuilder_Builder extends MyAppComponent.MyAppComponentBuilder {}
            }
            """
        ));
  }

  @Test
  void testOtherNested() throws Exception {
    compile(javaFile(
        "MyAppComponent",
        """
        package dev.apres.scaffolding.app.generator.test;

        import dev.apres.scaffolding.app.bootstrap.App;

        @App
        interface MyAppComponent {

          interface MyNestedApp {}

        }
        """
    ))
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyAppComponent_App",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dagger.Component;
            import dev.apres.scaffolding.app.bootstrap.BootstrapComponent;
            import dev.apres.scaffolding.app.bootstrap.BootstrapModule;
            import javax.inject.Singleton;

            @Singleton
            @Component(
                modules = { BootstrapModule.class }
            )
            interface _MyAppComponent_App extends MyAppComponent, BootstrapComponent {}
            """
        ));
  }

  @Test
  void testPublicApp() throws Exception {
    compile(javaFile(
        "MyAppComponent",
        """
        package dev.apres.scaffolding.app.generator.test;

        import dev.apres.scaffolding.app.bootstrap.App;

        @App
        public interface MyAppComponent {}
        """
    ))
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyAppComponent_App",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dagger.Component;
            import dev.apres.scaffolding.app.bootstrap.BootstrapComponent;
            import dev.apres.scaffolding.app.bootstrap.BootstrapModule;
            import javax.inject.Singleton;

            @Singleton
            @Component(modules = { BootstrapModule.class })
            public interface _MyAppComponent_App extends MyAppComponent, BootstrapComponent {}
            """
        ));
  }

  @Test
  void testWithModules() throws Exception {
    compile(
        myModule(1),
        myModule(2),
        javaFile(
            "MyAppComponent",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;

            @App(modules = { MyModule1.class, MyModule2.class })
            interface MyAppComponent {}
            """
        )
    )
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyAppComponent_App",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dagger.Component;
            import dev.apres.scaffolding.app.bootstrap.BootstrapComponent;
            import dev.apres.scaffolding.app.bootstrap.BootstrapModule;
            import javax.inject.Singleton;

            @Singleton
            @Component(modules = { BootstrapModule.class, MyModule1.class, MyModule2.class })
            interface _MyAppComponent_App extends MyAppComponent, BootstrapComponent {}
            """
        ));
  }

  @Test
  void testWithConfig() throws Exception {
    compile(
        myConfig(),
        javaFile(
            "MyAppComponent",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;

            @App(config = MyConfig.class)
            interface MyAppComponent {}
            """
        )
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            javaFile(
                "_MyAppComponent_App",
                """
                package dev.apres.scaffolding.app.generator.test;

                import dagger.Component;
                import dev.apres.scaffolding.app.bootstrap.BootstrapComponent;
                import dev.apres.scaffolding.app.bootstrap.BootstrapModule;
                import javax.inject.Singleton;

                @Singleton
                @Component(modules = { BootstrapModule.class, _MyConfig_Module.class })
                interface _MyAppComponent_App extends MyAppComponent, BootstrapComponent {}
                """
            ),
            configModule()
        );
  }

  @Test
  void testWithModulesAndConfig() throws Exception {
    compile(
        myModule(1),
        myModule(2),
        myConfig(),
        javaFile(
            "MyAppComponent",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;

            @App(modules = { MyModule1.class, MyModule2.class })
            interface MyAppComponent {}
            """
        )
    )
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyAppComponent_App",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dagger.Component;
            import dev.apres.scaffolding.app.bootstrap.BootstrapComponent;
            import dev.apres.scaffolding.app.bootstrap.BootstrapModule;
            import javax.inject.Singleton;

            @Singleton
            @Component(modules = { BootstrapModule.class, MyModule1.class, MyModule2.class })
            interface _MyAppComponent_App extends MyAppComponent, BootstrapComponent {}
            """
        ));
  }

  @Test
  void testConfigOnly() throws Exception {
    compile(
        javaFile(
            "MyConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;
            import dev.apres.scaffolding.config.AppConfig;

            @App.Config
            interface MyConfig extends AppConfig {}
            """
        )
    )
        .compilesWithoutError()
        .and()
        .generatesSources(configModule());
  }

  @Test
  void testAppWithConfigAndConfigWithAnnotation() throws Exception {
    compile(
        javaFile(
            "MyConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;
            import dev.apres.scaffolding.config.AppConfig;

            @App.Config
            interface MyConfig extends AppConfig {}
            """
        ),
        javaFile(
            "MyAppComponent",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;

            @App(config = MyConfig.class)
            interface MyAppComponent {}
            """
        )
    )
        .compilesWithoutError()
        .withNoteCount(2)
        .and()
        .generatesSources(
            javaFile(
                "_MyAppComponent_App",
                """
                package dev.apres.scaffolding.app.generator.test;

                import dagger.Component;
                import dev.apres.scaffolding.app.bootstrap.BootstrapComponent;
                import dev.apres.scaffolding.app.bootstrap.BootstrapModule;
                import javax.inject.Singleton;

                @Singleton
                @Component(modules = { BootstrapModule.class, _MyConfig_Module.class })
                interface _MyAppComponent_App extends MyAppComponent, BootstrapComponent {}
                """
            ),
            configModule()
        );
  }

  @Test
  void testConfigWithNestedConfig() throws Exception {
    compile(
        javaFile(
            "ChildConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.config.Config;

            interface ChildConfig extends Config {}
            """
        ),
        javaFile(
            "ParentConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.config.Config;

            interface ParentConfig extends Config {
              ChildConfig child();
            }
            """
        ),
        javaFile(
            "OtherConfig1",
            """
            package dev.apres.scaffolding.app.generator.test;

            interface OtherConfig1 extends ParentConfig {}
            """
        ),
        javaFile(
            "OtherConfig2",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.config.Config;

            interface OtherConfig2 extends Config {
              OtherConfig3 other3();
            }
            """
        ),
        javaFile(
            "OtherConfig3",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.config.Config;

            interface OtherConfig3 extends Config {}
            """
        ),
        javaFile(
            "MyConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;
            import dev.apres.scaffolding.config.AppConfig;

            @App.Config
            interface MyConfig extends AppConfig {
              String property();
              OtherConfig1 other1();
              OtherConfig2 other2();
            }
            """
        )
    )
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyConfig_Module",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dagger.Module;
            import dagger.Provides;
            import dev.apres.scaffolding.config.AppConfig;
            import dev.apres.scaffolding.config.manager.ConfigManager;
            import java.lang.Class;
            import javax.inject.Singleton;

            @Module
            interface _MyConfig_Module {

              @Provides
              @Singleton
              static Class<? extends AppConfig> provideAppConfigClass() {
                return MyConfig.class;
              }

              @Provides
              @Singleton
              static MyConfig provideMyConfig(ConfigManager configManager) {
                return configManager.config();
              }

              @Provides
              @Singleton
              static OtherConfig1 provideMyConfigOther1OtherConfig1(MyConfig config) {
                return config.other1();
              }

              @Provides
              @Singleton
              static ChildConfig provideMyConfigOtherConfig1ChildChildConfig(OtherConfig1 config) {
                return config.child();
              }

              @Provides
              @Singleton
              static OtherConfig2 provideMyConfigOther2OtherConfig2(MyConfig config) {
                return config.other2();
              }

              @Provides
              @Singleton
              static OtherConfig3 provideMyConfigOtherConfig2Other3OtherConfig3(OtherConfig2 config) {
                return config.other3();
              }

            }
            """
        ));
  }

  @Test
  void testRecursiveConfig() throws Exception {
    compile(
        javaFile(
            "RecursiveConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.config.Config;

            interface RecursiveConfig extends Config {
              RecursiveConfig parent();
            }
            """
        ),
        javaFile(
            "MyConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;
            import dev.apres.scaffolding.config.AppConfig;

            @App.Config
            interface MyConfig extends AppConfig {
              RecursiveConfig recursive();
            }
            """
        )
    )
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyConfig_Module",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dagger.Module;
            import dagger.Provides;
            import dev.apres.scaffolding.config.AppConfig;
            import dev.apres.scaffolding.config.manager.ConfigManager;
            import java.lang.Class;
            import javax.inject.Singleton;

            @Module
            interface _MyConfig_Module {

              @Provides
              @Singleton
              static Class<? extends AppConfig> provideAppConfigClass() {
                return MyConfig.class;
              }

              @Provides
              @Singleton
              static MyConfig provideMyConfig(ConfigManager configManager) {
                return configManager.config();
              }

              @Provides
              @Singleton
              static RecursiveConfig provideMyConfigRecursiveRecursiveConfig(MyConfig config) {
                return config.recursive();
              }

            }
            """
        ));
  }

  @Test
  void testDuplicateConfigWithoutQualifiers() throws Exception {
    compile(
        javaFile(
            "OtherConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.config.Config;

            interface OtherConfig extends Config {}
            """
        ),
        javaFile(
            "MyConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;
            import dev.apres.scaffolding.config.AppConfig;

            @App.Config
            interface MyConfig extends AppConfig {
              OtherConfig other1();
              OtherConfig other2();
            }
            """
        )
    )
        .failsToCompile()
        .withErrorContaining(
            "Config type 'dev.apres.scaffolding.app.generator.test.OtherConfig' already provided, add @Qualifier annotations to distinguish them");
  }

  @Test
  void testDuplicateConfigWithQualifiers() throws Exception {
    compile(
        javaFile(
            "OtherConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.config.Config;

            interface OtherConfig extends Config {}
            """
        ),
        javaFile(
            "MyConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;
            import dev.apres.scaffolding.config.AppConfig;
            import javax.inject.Qualifier;

            @App.Config
            interface MyConfig extends AppConfig {
              @Config1
              OtherConfig other1();
              @Config2
              @DefaultOther
              OtherConfig other2();

              @Qualifier
              @interface Config1 {}
              @Qualifier
              @interface Config2 {}
              @Qualifier
              @interface DefaultOther {}
            }
            """
        )
    )
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyConfig_Module",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dagger.Module;
            import dagger.Provides;
            import dev.apres.scaffolding.config.AppConfig;
            import dev.apres.scaffolding.config.manager.ConfigManager;
            import java.lang.Class;
            import javax.inject.Singleton;

            @Module
            interface _MyConfig_Module {

              @Provides
              @Singleton
              static Class<? extends AppConfig> provideAppConfigClass() {
                return MyConfig.class;
              }

              @Provides
              @Singleton
              static MyConfig provideMyConfig(ConfigManager configManager) {
                return configManager.config();
              }

              @Provides
              @Singleton
              @MyConfig.Config1
              static OtherConfig provideMyConfigOther1OtherConfig(MyConfig config) {
                return config.other1();
              }

              @Provides
              @Singleton
              @MyConfig.Config2
              static OtherConfig provideMyConfigOther2Config2OtherConfig(MyConfig config) {
                return config.other2();
              }

              @Provides
              @Singleton
              @MyConfig.DefaultOther
              static OtherConfig provideMyConfigOther2DefaultOtherOtherConfig(MyConfig config) {
                return config.other2();
              }

            }
            """
        ));
  }

  @Test
  void testOverriddenConfig() throws Exception {
    compile(
        javaFile(
            "OtherConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.config.Config;

            interface OtherConfig extends Config {}
            """
        ),
        javaFile(
            "GenericConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.config.Config;

            interface GenericConfig extends Config {

              OtherConfig other();

            }
            """
        ),
        javaFile(
            "SpecificConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            interface SpecificConfig extends GenericConfig {}
            """
        ),
        javaFile(
            "ParentConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.config.AppConfig;

            interface ParentConfig extends AppConfig {

              GenericConfig cfg();

            }
            """
        ),
        javaFile(
            "CustomConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            interface CustomConfig extends ParentConfig {

              @Override
              SpecificConfig cfg();

            }
            """
        ),
        javaFile(
            "MyConfig",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dev.apres.scaffolding.app.bootstrap.App;

            @App.Config
            interface MyConfig extends CustomConfig {}
            """
        )
    )
        .compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyConfig_Module",
            """
            package dev.apres.scaffolding.app.generator.test;

            import dagger.Module;
            import dagger.Provides;
            import dev.apres.scaffolding.config.AppConfig;
            import dev.apres.scaffolding.config.manager.ConfigManager;
            import java.lang.Class;
            import javax.inject.Singleton;

            @Module
            interface _MyConfig_Module {

              @Provides
              @Singleton
              static Class<? extends AppConfig> provideAppConfigClass() {
                return MyConfig.class;
              }

              @Provides
              @Singleton
              static MyConfig provideMyConfig(ConfigManager configManager) {
                return configManager.config();
              }

              @Provides
              @Singleton
              static SpecificConfig provideMyConfigCfgSpecificConfig(MyConfig config) {
                return config.cfg();
              }

              @Provides
              @Singleton
              static OtherConfig provideMyConfigSpecificConfigOtherOtherConfig(SpecificConfig config) {
                return config.other();
              }

              @Provides
              @Singleton
              static GenericConfig provideMyConfigCfgGenericConfig(MyConfig config) {
                return config.cfg();
              }

            }
            """
        ));
  }

  private CompileTester compile(JavaFileObject source) {
    return compile(List.of(source), List.of(new AppProcessor()));
  }

  private CompileTester compile(JavaFileObject... sources) {
    return compile(List.of(sources), List.of(new AppProcessor()));
  }

  private JavaFileObject myModule(int n) {
    return javaFile(
        "MyModule" + n,
        Messages.format("""
                        package dev.apres.scaffolding.app.generator.test;

                        import dagger.Module;

                        @Module
                        interface MyModule{} {}
                        """, n)
    );
  }

  private JavaFileObject myConfig() {
    return javaFile(
        "MyConfig",
        """
        package dev.apres.scaffolding.app.generator.test;

        import dev.apres.scaffolding.config.AppConfig;

        interface MyConfig extends AppConfig {}
        """
    );
  }

  private JavaFileObject configModule() {
    return javaFile(
        "_MyConfig_Module",
        """
        package dev.apres.scaffolding.app.generator.test;

        import dagger.Module;
        import dagger.Provides;
        import dev.apres.scaffolding.config.AppConfig;
        import dev.apres.scaffolding.config.manager.ConfigManager;
        import java.lang.Class;
        import javax.inject.Singleton;

        @Module
        interface _MyConfig_Module {

          @Provides
          @Singleton
          static Class<? extends AppConfig> provideAppConfigClass() {
            return MyConfig.class;
          }

          @Provides
          @Singleton
          static MyConfig provideMyConfig(ConfigManager configManager) {
            return configManager.config();
          }

        }
        """
    );
  }

}
