package hook;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class Hook {

    // Base da API (ajuste conforme seu ambiente)
    // Você pode sobrescrever via -Dapi.baseUrl=http://localhost:8081/api
    private static final String BASE_URL =
            System.getProperty("api.baseUrl", "http://localhost:8080/api");

    @After(order = 0, value = "@regressivo")
    public void limparUsuarioJoseAntes() {
        RestAssured.baseURI = BASE_URL;

        Response r = given()
                .when()
                .delete("/usuarios/email/jose");

        // Se o profile não for "test", seu endpoint lança RuntimeException -> 500
        // Ideal é rodar com profile test. Se quiser, trate aqui:
        if (r.statusCode() == 204) {
            System.out.println("Usuário 'jose@email.com' removido (pré-cenário).");
        } else {
            System.out.printf("DELETE pré-cenário retornou %d (%s)%n",
                    r.statusCode(), r.getBody().asString());
        }
    }

}
