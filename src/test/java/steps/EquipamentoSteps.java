package steps;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Quando;

import io.restassured.response.Response;
import service.EquipamentoService;
import service.LeituraService;
import service.AuthorizationService;

import java.util.List;
import java.util.Map;

public class EquipamentoSteps {

    private final EquipamentoService equipamentoService = new EquipamentoService();
    private final LeituraService leituraService = new LeituraService();
    private final AuthorizationService authorizationService = new AuthorizationService();
    
    private Response currentResponse = null;
    private String authToken = null;

    // ==========================
    // LOGIN E AUTENTICAÇÃO (reutilizando steps existentes)
    // ==========================

    @Quando("eu fizer login no sistema")
    public void euFizerLoginNoSistema() {
        // Configura credenciais padrão para equipamentos
        authorizationService.setFieldsLogin("email", "novousuario@gmail.com");
        authorizationService.setFieldsLogin("senha", "senha123");
        
        authorizationService.login("/auth/login");
        currentResponse = authorizationService.response;
        
        if (currentResponse.statusCode() == 200) {
            authToken = authorizationService.extractToken();
            equipamentoService.setAuthToken(authToken);
            leituraService.setAuthToken(authToken);
        }
    }

    // ==========================
    // SETUP DOS DADOS
    // ==========================

    @Dado("que os dados do equipamento estão configurados")
    public void dadosEquipamentoConfigurados() {
        // Dados do equipamento serão configurados através da tabela de dados
    }

    @Dado("que os dados da leitura estão configurados")
    public void dadosLeituraConfigurados() {
        // Dados da leitura serão configurados através da tabela de dados
    }

    // ==========================
    // EQUIPAMENTOS
    // ==========================

    @E("eu tenho os seguintes dados do equipamento:")
    public void euTenhoOsSeguintesDadosDoEquipamento(List<Map<String, String>> rows) {
        for (Map<String, String> columns : rows) {
            equipamentoService.setFieldsEquipamento(columns.get("campo"), columns.get("valor"));
        }
    }

    @E("eu enviar a requisição para o endpoint {string} de cadastro de equipamentos")
    public void euEnviarARequisiçãoParaOEndpointDeCadastroDeEquipamentos(String endpoint) {
        equipamentoService.createEquipamento(endpoint);
        currentResponse = equipamentoService.response;
        // Compartilhar a resposta com CadastroUsuarioSteps
        CadastroUsuarioSteps.setSharedResponse(currentResponse);
    }

    @E("eu enviar a requisição GET para o endpoint {string}")
    public void euEnviarARequisiçãoGETParaOEndpoint(String endpoint) {
        equipamentoService.getEquipamentos(endpoint);
        currentResponse = equipamentoService.response;
        // Compartilhar a resposta com CadastroUsuarioSteps
        CadastroUsuarioSteps.setSharedResponse(currentResponse);
    }

    @Quando("eu faço a solicitação para cadastrar um equipamento")
    public void facaSolicitacaoCadastrarEquipamento() {
        if (authToken == null) {
            throw new IllegalStateException("Token de autenticação não encontrado. Execute o login primeiro.");
        }
        equipamentoService.createEquipamento("/equipamentos");
        currentResponse = equipamentoService.response;
        // Compartilhar a resposta com CadastroUsuarioSteps
        CadastroUsuarioSteps.setSharedResponse(currentResponse);
    }

    @Quando("eu faço a solicitação para listar equipamentos")
    public void facaSolicitacaoListarEquipamentos() {
        if (authToken == null) {
            throw new IllegalStateException("Token de autenticação não encontrado. Execute o login primeiro.");
        }
        equipamentoService.getEquipamentos("/equipamentos");
        currentResponse = equipamentoService.response;
        // Compartilhar a resposta com CadastroUsuarioSteps
        CadastroUsuarioSteps.setSharedResponse(currentResponse);
    }

    // ==========================
    // LEITURAS
    // ==========================

    @E("eu tenho os seguintes dados de leitura:")
    public void euTenhoOsSeguintesDadosDeLeitura(List<Map<String, String>> rows) {
        for (Map<String, String> columns : rows) {
            leituraService.setFieldsLeitura(columns.get("campo"), columns.get("valor"));
        }
    }

    @E("eu enviar a requisição para o endpoint {string} de registro de leitura")
    public void euEnviarARequisiçãoParaOEndpointDeRegistroDeLeitura(String endpoint) {
        leituraService.createLeitura(endpoint);
        currentResponse = leituraService.response;
        // Compartilhar a resposta com CadastroUsuarioSteps
        CadastroUsuarioSteps.setSharedResponse(currentResponse);
    }

    @Quando("eu faço a solicitação para registrar uma leitura")
    public void facaSolicitacaoRegistrarLeitura() {
        if (authToken == null) {
            throw new IllegalStateException("Token de autenticação não encontrado. Execute o login primeiro.");
        }
        leituraService.createLeitura("/leituras");
        currentResponse = leituraService.response;
        // Compartilhar a resposta com CadastroUsuarioSteps
        CadastroUsuarioSteps.setSharedResponse(currentResponse);
    }




}