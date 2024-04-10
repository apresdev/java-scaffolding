package dev.apres.scaffolding.generator.annotproc;

import java.util.List;
import javax.tools.JavaFileObject;

import com.google.common.base.Joiner;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.test.BaseTest;

class RecursiveParameterizedVisitorTest extends BaseTest implements TestAnnotationProcessor {

  @Test
  void testTopLevelNonParameterized() throws Exception {
    compile(javaFile("MyClass", """
                                package test;

                                import dev.apres.scaffolding.generator.annotproc.ProcTestAnnot;

                                @ProcTestAnnot
                                interface MyClass {
                                  String field();
                                }
                                """), List.of(new RecursiveVisitorTestProcessor()))
        .compilesWithoutError()
        .and()
        .generatesSources(generated());
  }

  @Test
  void testParentInterfaceNonParameterized() throws Exception {
    compile(
        List.of(
            javaFile("MyParent", """
                                 package test;

                                 interface MyParent {
                                   String field();
                                 }
                                 """),
            javaFile("MyClass", """
                                package test;

                                import dev.apres.scaffolding.generator.annotproc.ProcTestAnnot;

                                @ProcTestAnnot
                                interface MyClass extends MyParent {}
                                """
            )
        ),
        List.of(new RecursiveVisitorTestProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(generated());
  }

  @Test
  void testGrandParentInterfaceNonParameterized() throws Exception {
    compile(
        List.of(
            javaFile("MyGrandParent", """
                                      package test;

                                      interface MyGrandParent {
                                        String field();
                                      }
                                      """),
            javaFile("MyParent", """
                                 package test;

                                 interface MyParent extends MyGrandParent {}
                                 """),
            javaFile("MyClass", """
                                package test;

                                import dev.apres.scaffolding.generator.annotproc.ProcTestAnnot;

                                @ProcTestAnnot
                                interface MyClass extends MyParent {}
                                """
            )
        ),
        List.of(new RecursiveVisitorTestProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(generated());
  }

  @Test
  void testParentInterfaceParameterized() throws Exception {
    compile(
        List.of(
            javaFile("MyParent", """
                                 package test;

                                 interface MyParent<T> {
                                   T field();
                                 }
                                 """),
            javaFile("MyClass", """
                                package test;

                                import dev.apres.scaffolding.generator.annotproc.ProcTestAnnot;

                                @ProcTestAnnot
                                interface MyClass extends MyParent<String> {}
                                """
            )
        ),
        List.of(new RecursiveVisitorTestProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(generated());
  }

  @Test
  void testGrandParentInterfaceParameterized() throws Exception {
    compile(
        List.of(
            javaFile("MyGrandParent", """
                                      package test;

                                      interface MyGrandParent<T> {
                                        T field();
                                      }
                                      """),
            javaFile("MyParent", """
                                 package test;

                                 interface MyParent<U> extends MyGrandParent<U> {}
                                 """),
            javaFile("MyClass", """
                                package test;

                                import dev.apres.scaffolding.generator.annotproc.ProcTestAnnot;

                                @ProcTestAnnot
                                interface MyClass extends MyParent<String> {}
                                """
            )
        ),
        List.of(new RecursiveVisitorTestProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(generated());
  }

  @Test
  void testParentInterfaceParameterizedList() throws Exception {
    compile(
        List.of(
            javaFile("MyParent", """
                                 package test;

                                 import java.util.List;

                                 interface MyParent<T> {
                                   List<T> field();
                                 }
                                 """),
            javaFile("MyClass", """
                                package test;

                                import dev.apres.scaffolding.generator.annotproc.ProcTestAnnot;

                                @ProcTestAnnot
                                interface MyClass extends MyParent<String> {}
                                """
            )
        ),
        List.of(new RecursiveVisitorTestProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(generated(
            List.of(
                "java.lang.String",
                "java.util.List",
                "java.lang.Iterable"
            ),
            "List<String>",
            "Iterable<String>"
        ));
  }

  @Test
  void testParentInterfaceParameterizedMap() throws Exception {
    compile(
        List.of(
            javaFile("MyParent", """
                                 package test;

                                 import java.util.Map;

                                 interface MyParent<K, V> {
                                   Map<K, V> field();
                                 }
                                 """),
            javaFile("MyClass", """
                                package test;

                                import dev.apres.scaffolding.generator.annotproc.ProcTestAnnot;

                                @ProcTestAnnot
                                interface MyClass extends MyParent<String, Integer> {}
                                """
            )
        ),
        List.of(new RecursiveVisitorTestProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(generated(
            List.of(
                "java.lang.String",
                "java.lang.Integer",
                "java.util.Map"
            ),
            "Map<String, Integer>",
            "Map<String, ? extends Integer>"
        ));
  }

  @Test
  void testParentInterfaceParameterizedMapNonFinaleKey() throws Exception {
    compile(
        List.of(
            javaFile("MyParent", """
                                 package test;

                                 import java.util.Map;

                                 interface MyParent<K, V> {
                                   Map<K, V> field();
                                 }
                                 """),
            javaFile("MyClass", """
                                package test;

                                import dev.apres.scaffolding.generator.annotproc.ProcTestAnnot;

                                @ProcTestAnnot
                                interface MyClass extends MyParent<Object, Integer> {}
                                """
            )
        ),
        List.of(new RecursiveVisitorTestProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(generated(
            List.of(
                "java.lang.Object",
                "java.lang.Integer",
                "java.util.Map"
            ),
            "Map<Object, Integer>",
            "Map<?, ? extends Integer>"
        ));
  }

  private JavaFileObject generated() {
    return generated(List.of("java.lang.String"), "String", "String");
  }

  private JavaFileObject generated(List<String> imports, String returnType, String paramType) {
    return javaFile("test.Generated", Messages.format(
        """
        package test

        {}

        interface Generated {
          {} field({} value);
        }
        """,
        Joiner.on(";\n").join(imports.stream().map(s -> "import " + s).sorted().iterator()), returnType, paramType
    ));
  }

}
