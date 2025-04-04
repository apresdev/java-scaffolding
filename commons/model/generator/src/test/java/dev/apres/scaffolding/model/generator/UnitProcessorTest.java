package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

class UnitProcessorTest extends BaseModelProcessorTest {

  @Test
  void testUnitQuantity() throws Exception {
    compile(source("""
                   package dev.apres.scaffolding.model.generator.test;

                   import dev.apres.scaffolding.model.annotation.Model;
                   import dev.apres.scaffolding.unit.ByteUnit;
                   import dev.apres.scaffolding.unit.UnitQuantity;
                   import javax.annotation.Nonnull;

                   @Model
                   public interface MyModel {
                     @Nonnull
                     UnitQuantity<ByteUnit> bytes();
                   }
                   """))
        .compilesWithoutError()
        .and()
        .generatesSources(
            expected(expectedModel("MyModel")),
            javaFile("_MyModel_bytes_Deserializer", expectedDeserializer("MyModel")),
            javaFile("_MyModel_bytes_Serializer", expectedSerializer("MyModel"))
        );
  }

  @Test
  void testUnitQuantityFromGenericParentModel() throws Exception {
    compile(
        javaFile("MyParentModel", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  interface MyParentModel<T> {
                                    T bytes();
                                  }
                                  """),
        source("""
               package dev.apres.scaffolding.model.generator.test;

               import dev.apres.scaffolding.model.annotation.Model;
               import dev.apres.scaffolding.unit.ByteUnit;
               import dev.apres.scaffolding.unit.UnitQuantity;
               import javax.annotation.Nonnull;

               @Model
               public interface MyModel extends MyParentModel<UnitQuantity<ByteUnit>> {}
               """)
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            expected(expectedModel("MyParentModel")),
            javaFile("_MyModel_bytes_Deserializer", expectedDeserializer("MyParentModel")),
            javaFile("_MyModel_bytes_Serializer", expectedSerializer("MyParentModel"))
        );
  }

  @Test
  void testUnitQuantityFromParameterizedParentModel() throws Exception {
    compile(
        javaFile("MyParentModel", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  import dev.apres.scaffolding.unit.Unit;
                                  import dev.apres.scaffolding.unit.UnitQuantity;

                                  interface MyParentModel<U extends Enum<U> & Unit<U>> {
                                    UnitQuantity<U> bytes();
                                  }
                                  """),
        source("""
               package dev.apres.scaffolding.model.generator.test;

               import dev.apres.scaffolding.model.annotation.Model;
               import dev.apres.scaffolding.unit.ByteUnit;
               import dev.apres.scaffolding.unit.UnitQuantity;
               import javax.annotation.Nonnull;

               @Model
               public interface MyModel extends MyParentModel<ByteUnit> {}
               """)
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            expected(expectedModel("MyParentModel")),
            javaFile("_MyModel_bytes_Deserializer", expectedDeserializer("MyParentModel")),
            javaFile("_MyModel_bytes_Serializer", expectedSerializer("MyParentModel"))
        );
  }

  private String expectedModel(String declaredIn) {
    return Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.annotation.JsonProperty;
        import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
        import com.fasterxml.jackson.databind.annotation.JsonSerialize;
        import dev.apres.scaffolding.unit.ByteUnit;
        import dev.apres.scaffolding.unit.UnitQuantity;
        import java.lang.Override;
        import javax.annotation.Nonnull;
        import javax.annotation.Nullable;
        import javax.annotation.processing.Generated;
        import org.immutables.value.Value;

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.{}#bytes", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("bytes")
          @JsonDeserialize(using = _MyModel_bytes_Deserializer.class)
          @JsonSerialize(using = _MyModel_bytes_Serializer.class)
          public abstract UnitQuantity<ByteUnit> bytes();
        }
        """, defaultGeneratedModelAnnotations(), declaredIn);
  }

  private String expectedDeserializer(String declaredIn) {
    return Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.core.JsonParser;
        import com.fasterxml.jackson.databind.DeserializationContext;
        import com.fasterxml.jackson.databind.JsonDeserializer;
        import dev.apres.scaffolding.unit.ByteUnit;
        import dev.apres.scaffolding.unit.UnitQuantity;
        import java.io.IOException;
        import java.lang.Override;
        import java.lang.SuppressWarnings;
        import javax.annotation.processing.Generated;

        @Generated({ "dev.apres.scaffolding.model.generator.test.{}#bytes()", "dev.apres.scaffolding.model.generator.ModelProcessor" })
        class _MyModel_bytes_Deserializer extends JsonDeserializer<UnitQuantity<ByteUnit>> {
          @Override
          @SuppressWarnings({ "unchecked" })
          public UnitQuantity<ByteUnit> deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            if (parser.isExpectedStartObjectToken()) {
              var type = context.getTypeFactory().constructParametricType(UnitQuantity.class, ByteUnit.class);
              return context.readValue(parser, type);
            }
            return UnitQuantity.parse(parser.getText(), ByteUnit.class);
          }
        }
        """, declaredIn);
  }

  private String expectedSerializer(String declaredIn) {
    return Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.core.JsonGenerator;
        import com.fasterxml.jackson.databind.JsonSerializer;
        import com.fasterxml.jackson.databind.SerializerProvider;
        import dev.apres.scaffolding.unit.ByteUnit;
        import dev.apres.scaffolding.unit.UnitQuantity;
        import java.io.IOException;
        import java.lang.Override;
        import javax.annotation.processing.Generated;

        @Generated({ "dev.apres.scaffolding.model.generator.test.{}#bytes()", "dev.apres.scaffolding.model.generator.ModelProcessor" })
        class _MyModel_bytes_Serializer extends JsonSerializer<UnitQuantity<ByteUnit>> {
          @Override
          public void serialize(UnitQuantity<ByteUnit> value, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
            jsonGenerator.writeString(value.toString());
          }
        }
        """, declaredIn);
  }

}
