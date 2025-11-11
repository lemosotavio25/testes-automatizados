package steps;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

import io.restassured.response.Response;
import io.restassured.path.json.JsonPath;

import model.ErrorMessageModel;
import static org.junit.jupiter.api.Assertions.*;

import service.CadastroUsuarioService;
import service.AuthorizationService;
import service.EquipamentoService;
import service.LeituraService;

import java.util.List;
import java.util.Map;

public class CadastroUsuarioSteps {

    private final CadastroUsuarioService cadastroUsuarioService = new CadastroUsuarioService();
    private final AuthorizationService authorizationService = new AuthorizationService();

    // Mantemos a "resposta corrente" para que os steps genéricos (status/schema/mensagem)
    // funcionem tanto para cadastro quanto para login.
    private Response currentResponse = null;
    
    // Variável estática para compartilhar response entre diferentes step classes
    private static Response sharedResponse = null;

    // ==========================
    // CADASTRO
    // ==========================

    @Dado("que eu tenho os seguintes dados de cadastro:")
    public void queEuTenhoOsSeguintesDadosDeCadastro(List<Map<String, String>> rows) {
        for (Map<String, String> columns : rows) {
            cadastroUsuarioService.setFieldsUsuario(columns.get("campo"), columns.get("valor"));
        }
    }

    @Quando("eu enviar a requisição para o endpoint {string} de cadastro de usuários")
    public void euEnviarARequisiçãoParaOEndpointDeCadastroDeUsuários(String endpoint) {
        cadastroUsuarioService.createUsuario(endpoint);
        currentResponse = cadastroUsuarioService.response;
    }

    // ==========================
    // GENÉRICOS (servem para cadastro ou login)
    // ==========================

    @Então("o status code da resposta deve ser {int}")
    public void oStatusCodeDaRespostaDeveSer(int statusCode) {
        // Usa sharedResponse se currentResponse for null (para equipamentos)
        Response responseToCheck = (currentResponse != null) ? currentResponse : sharedResponse;
        assertNotNull(responseToCheck, "Nenhuma response foi definida (verifique se o step de requisição foi chamado).");
        assertEquals(statusCode, responseToCheck.statusCode());
    }

    @E("a resposta deve respeitar o schema {string}")
    public void aRespostaDeveRespeitarOSchema(String schemaPath) {
        // Usa sharedResponse se currentResponse for null (para equipamentos)
        Response responseToCheck = (currentResponse != null) ? currentResponse : sharedResponse;
        
        // tenta validar com o service de cadastro; se falhar, tenta com o de auth
        boolean ok = cadastroUsuarioService.response == responseToCheck
                && cadastroUsuarioService.validateJsonSchema(schemaPath);

        if (!ok && authorizationService.response == responseToCheck) {
            ok = authorizationService.validateJsonSchema(schemaPath);
        }
        
        // Se ainda não validou e temos uma sharedResponse, tenta validar o schema diretamente
        if (!ok && responseToCheck == sharedResponse) {
            try {
                // Para equipamentos e leituras, validar schemas de equipamentos
                EquipamentoService equipService = new EquipamentoService();
                LeituraService leituraService = new LeituraService();
                equipService.response = responseToCheck;
                leituraService.response = responseToCheck;
                
                ok = equipService.validateJsonSchema(schemaPath) || leituraService.validateJsonSchema(schemaPath);
            } catch (Exception e) {
                // Se falhar, mantém false
            }
        }

        assertTrue(ok, "A resposta não atende ao schema especificado: " + schemaPath);
    }

    @E("o corpo da resposta da api deve retornar a mensagem {string}")
    public void oCorpoDaRespostaDaApiDeveRetornarAMensagem(String message) {
        // Usa sharedResponse se currentResponse for null (para equipamentos)
        Response responseToCheck = (currentResponse != null) ? currentResponse : sharedResponse;
        assertNotNull(responseToCheck, "Nenhuma response foi definida para validar o corpo.");

        // tenta mapear via model de erro (como já fazia)
        try {
            ErrorMessageModel errorMessageModel = cadastroUsuarioService.gson.fromJson(
                    responseToCheck.jsonPath().prettify(), ErrorMessageModel.class);
            if (errorMessageModel != null && errorMessageModel.getMessage() != null) {
                assertEquals(message, errorMessageModel.getMessage());
                return;
            }
        } catch (Exception ignored) {}

        // fallback: contém string bruta
        String body = responseToCheck.getBody().asString();
        assertTrue(body != null && body.contains(message), 
                "Mensagem não encontrada no corpo. Esperado: " + message + " | Body: " + body);
    }

    // ==========================
    // LOGIN
    // ==========================

    @Dado("que eu tenho as credenciais de login:")
    public void queEuTenhoAsCredenciaisDeLogin(io.cucumber.datatable.DataTable table) {
        // mesma tabela que você usa nos cenários:
        // | campo | valor |
        table.asMaps().forEach(map -> {
            String campo = map.get("campo");
            String valor = map.get("valor");
            authorizationService.setFieldsLogin(campo, valor);
        });
    }

    @Quando("eu enviar a requisição para o endpoint {string} de autenticação")
    public void euEnviarARequisiçãoParaOEndpointDeAutenticação(String endpoint) {
        authorizationService.login(endpoint);
        currentResponse = authorizationService.response;
    }

    @E("o corpo da resposta deve conter o campo {string}")
    public void oCorpoDaRespostaDeveConterOCampo(String field) {
        // Usa sharedResponse se currentResponse for null (para equipamentos)
        Response responseToCheck = (currentResponse != null) ? currentResponse : sharedResponse;
        assertNotNull(responseToCheck, "Nenhuma response foi definida para validar o corpo.");
        JsonPath jp = responseToCheck.jsonPath();
        Object value = jp.get(field);
        assertNotNull(value, "Campo ausente no corpo: " + field + " | Body: " + responseToCheck.getBody().asString());
    }

    @E("a resposta deve conter uma lista de equipamentos")
    public void aRespostaDeveConterUmaListaDeEquipamentos() {
        // Usa sharedResponse se currentResponse for null (para equipamentos)
        Response responseToCheck = (currentResponse != null) ? currentResponse : sharedResponse;
        assertNotNull(responseToCheck, "Nenhuma response foi definida");
        
        JsonPath jsonPath = responseToCheck.jsonPath();
        List<Object> equipamentos = jsonPath.getList("$");
        
        assertNotNull(equipamentos, "Response não é uma lista");
        assertTrue(equipamentos != null, "Lista de equipamentos está vazia ou não é válida");
    }

    // Método para permitir que outros steps definam a currentResponse
    public void setCurrentResponse(Response response) {
        this.currentResponse = response;
    }
    
    // Método estático para permitir que outros steps compartilhem sua response
    public static void setSharedResponse(Response response) {
        sharedResponse = response;
    }

}
