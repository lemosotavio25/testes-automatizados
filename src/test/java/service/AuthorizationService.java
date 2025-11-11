package service;

import com.google.gson.annotations.Expose;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static io.restassured.RestAssured.given;

public class AuthorizationService {

    // ---- DTO de credenciais (compatível com LoginDTO: email, senha)
    public static class Credenciais {
        @Expose private String email;
        @Expose private String senha;

        public void setCampo(String campo, String valor) {
            switch (campo) {
                case "email" -> this.email = valor;
                case "senha" -> this.senha = valor;
                default -> throw new IllegalStateException("Campo de login inválido: " + campo);
            }
        }
    }

    private final Credenciais credenciais = new Credenciais();

    public final Gson gson = new GsonBuilder()
            .excludeFieldsWithoutExposeAnnotation()
            .create();

    public Response response;
    private final String baseUrl = "http://localhost:8080";
    private final ObjectMapper mapper = new ObjectMapper();

    // permite reaproveitar caminho se quiser manter convenção de schemas
    public String schemasBasePath = "schemas/"; // relativo ao classpath (src/test/resources/schemas/)

    // -------- setters no mesmo estilo do CadastroUsuarioService
    public void setFieldsLogin(String field, String value) {
        credenciais.setCampo(field, value);
    }

    // -------- executa POST /auth/login (ou outro endpoint informado)
    public void login(String endpoint) {
        String url = baseUrl + endpoint;
        String bodyToSend = gson.toJson(credenciais);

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

    // -------- extrai token tolerante a chaves diferentes
    public String extractToken() {
        if (response == null) return null;
        List<String> candidateKeys = Arrays.asList(
                "token", "access_token", "jwt", "authorization", "tokenJWT"
        );
        for (String key : candidateKeys) {
            String v = response.jsonPath().getString(key);
            if (v != null && !v.isBlank()) return v;
        }
        // fallback: TokenDTO como string simples no body?
        String raw = response.getBody().asString();
        if (raw != null && raw.startsWith("\"") && raw.endsWith("\"")) {
            // body é uma string JSON pura
            return raw.substring(1, raw.length() - 1);
        }
        return null;
    }

    // -------- valida mensagem de erro no corpo (string exata)
    public boolean bodyContainsMessage(String expectedMessage) {
        if (response == null) return false;
        String actual = response.getBody().asString();
        return actual != null && actual.contains(expectedMessage);
    }

    // -------- valida schema JSON do response (mesma ideia do teu service)
    public boolean validateJsonSchema(String schemaRelativePath) {
        try {
            // exemplo de caminho: "schemas/login_sucesso_schema.json"
            InputStream schemaStream = this.getClass()
                    .getClassLoader()
                    .getResourceAsStream(schemaRelativePath);

            if (schemaStream == null) {
                throw new RuntimeException("Schema não encontrado no classpath: " + schemaRelativePath);
            }

            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaStream);

            String responseBody = response.getBody().asString();
            JsonNode jsonNode = mapper.readTree(responseBody);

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
