import com.google.gson.Gson;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ConsultaCambio {
    private final String apiKey;

    public ConsultaCambio(String apiKey) {
        this.apiKey = apiKey;
    }

    public Cambio buscaCambio(String base, String alvo) {
        URI endereco = URI.create(
                "https://v6.exchangerate-api.com/v6/" + apiKey + "/pair/" + base + "/" + alvo);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(endereco)
                .build();

        try {
            HttpResponse<String> response = HttpClient
                    .newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Erro HTTP: " + response.statusCode());
            }

            Cambio cambio = new Gson().fromJson(response.body(), Cambio.class);
            if (cambio == null || !"success".equalsIgnoreCase(cambio.result())) {
                String erro = cambio == null ? "resposta vazia" : cambio.error_type();
                throw new RuntimeException("Erro da API: " + erro);
            }

            return cambio;
        } catch (Exception e) {
            throw new RuntimeException("Nao consegui obter a taxa de cambio.");
        }
    }
}
