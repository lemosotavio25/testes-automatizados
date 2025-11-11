package service;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.restassured.http.ContentType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import model.Usuario;
import org.json.JSONObject;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.io.InputStream;
import java.util.Set;

import static io.restassured.RestAssured.given;

public class CadastroUsuarioService {
    final Usuario usuario = new Usuario();
    public final Gson gson = new GsonBuilder()
            .excludeFieldsWithoutExposeAnnotation()
            .create();
    public Response response;
    String baseUrl = "http://localhost:8080";
    String schemasPath = "src/test/resources/schemas/";
    JSONObject jsonSchema;
    private final ObjectMapper mapper = new ObjectMapper();


    public void setFieldsUsuario(String field, String value){
        switch (field){
            case "nome" -> usuario.setNome(value);
            case "email"-> usuario.setEmail(value);
            case "senha" -> usuario.setSenha(value);
            default -> throw new IllegalStateException("Erro ao inserir" + field);

        }
    }

    public void createUsuario(String endpoint){
        String url = baseUrl + endpoint;
        String bodyToSend = gson.toJson(usuario);
        response = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(bodyToSend)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }

    public boolean validateJsonSchema(String schemaPath) {
        try {
            // Carrega o schema do classpath
            InputStream schemaStream = this.getClass().getClassLoader().getResourceAsStream(schemaPath);
            if (schemaStream == null) {
                throw new RuntimeException("Schema não encontrado: " + schemaPath);
            }
            
            // Cria o factory e o schema
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaStream);
            
            // Converte a resposta para JsonNode
            String responseBody = response.getBody().asString();
            JsonNode jsonNode = mapper.readTree(responseBody);
            
            // Valida o JSON contra o schema
            Set<ValidationMessage> errors = schema.validate(jsonNode);
            
            if (!errors.isEmpty()) {
                System.out.println("Erros de validação do schema:");
                for (ValidationMessage error : errors) {
                    System.out.println("- " + error.getMessage());
                }
                return false;
            }
            
            return true;
        } catch (Exception e) {
            System.out.println("Erro ao validar schema: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

}
