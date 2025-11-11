package service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.restassured.http.ContentType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import model.Equipamento;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.io.InputStream;
import java.util.Set;

import static io.restassured.RestAssured.given;

public class EquipamentoService {
    final Equipamento equipamento = new Equipamento();
    public final Gson gson = new GsonBuilder()
            .excludeFieldsWithoutExposeAnnotation()
            .create();
    public Response response;
    String baseUrl = "http://localhost:8080";
    private final ObjectMapper mapper = new ObjectMapper();
    private String authToken;

    public void setAuthToken(String token) {
        this.authToken = token;
    }

    public void setFieldsEquipamento(String field, String value) {
        switch (field) {
            case "nome" -> equipamento.setNome(value);
            case "localizacao" -> equipamento.setLocalizacao(value);
            case "status" -> equipamento.setStatus(value);
            case "consumoWatts" -> equipamento.setConsumoWatts(Integer.valueOf(value));
            case "limiteEnergia" -> equipamento.setLimiteEnergia(Integer.valueOf(value));
            default -> throw new IllegalStateException("Erro ao inserir campo: " + field);
        }
    }

    public void createEquipamento(String endpoint) {
        String url = baseUrl + endpoint;
        String bodyToSend = gson.toJson(equipamento);
        
        response = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Bearer " + authToken)
                .body(bodyToSend)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }

    public void getEquipamentos(String endpoint) {
        String url = baseUrl + endpoint;
        
        response = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get(url)
                .then()
                .extract()
                .response();
    }

    public boolean validateJsonSchema(String schemaPath) {
        try {
            InputStream schemaStream = this.getClass().getClassLoader().getResourceAsStream(schemaPath);
            if (schemaStream == null) {
                throw new RuntimeException("Schema não encontrado: " + schemaPath);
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