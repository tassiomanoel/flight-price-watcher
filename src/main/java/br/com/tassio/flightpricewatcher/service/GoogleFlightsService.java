package br.com.tassio.flightpricewatcher.service;

import br.com.tassio.flightpricewatcher.model.OfertaVoo;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class GoogleFlightsService {

    private final RestClient restClient;
    private final String apiKey;

    public GoogleFlightsService(
            @Value("${serpapi.base-url}") String baseUrl,
            @Value("${serpapi.api-key}") String apiKey) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public Optional<OfertaVoo> buscarMelhorOferta(String origem, String destino, String dataIda, String dataVolta) {
        boolean temVolta = dataVolta != null && !dataVolta.isBlank();

        JsonNode response = restClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/search.json")
                            .queryParam("engine", "google_flights")
                            .queryParam("departure_id", origem)
                            .queryParam("arrival_id", destino)
                            .queryParam("outbound_date", dataIda)
                            .queryParam("type", temVolta ? "1" : "2")
                            .queryParam("currency", "BRL")
                            .queryParam("hl", "pt-br")
                            .queryParam("gl", "br")
                            .queryParam("api_key", apiKey);

                    if (temVolta) {
                        builder.queryParam("return_date", dataVolta);
                    }
                    return builder.build();
                })
                .retrieve()
                .body(JsonNode.class);

        if (response == null) {
            return Optional.empty();
        }

        String linkBusca = response.path("search_metadata")
                .path("google_flights_url")
                .asText("https://www.google.com/travel/flights");

        OfertaVoo melhorOferta = null;
        melhorOferta = extrairMelhorDaLista(response.path("best_flights"), melhorOferta, linkBusca);
        melhorOferta = extrairMelhorDaLista(response.path("other_flights"), melhorOferta, linkBusca);

        if (melhorOferta == null) {
            return Optional.empty();
        }

        LocalDate ida = LocalDate.parse(dataIda);
        LocalDate volta = temVolta ? LocalDate.parse(dataVolta) : null;
        return Optional.of(melhorOferta.comDatas(ida, volta));
    }

    private OfertaVoo extrairMelhorDaLista(JsonNode listaVoos, OfertaVoo melhorAtual, String linkBusca) {
        if (!listaVoos.isArray()) {
            return melhorAtual;
        }

        for (JsonNode opcao : listaVoos) {
            JsonNode priceNode = opcao.path("price");
            if (!priceNode.isNumber()) {
                continue;
            }

            BigDecimal preco = priceNode.decimalValue();
            if (melhorAtual == null || preco.compareTo(melhorAtual.precoTotal()) < 0) {
                JsonNode trechos = opcao.path("flights");
                String companhia = "Não informada";
                String horarioPartida = "--:--";
                String tipoVoo = "Direto";

                if (trechos.isArray() && !trechos.isEmpty()) {
                    JsonNode primeiroTrecho = trechos.get(0);
                    companhia = primeiroTrecho.path("airline").asText("Não informada");

                    String dataHoraCompleta = primeiroTrecho.path("departure_airport").path("time").asText("");
                    if (dataHoraCompleta.contains(" ")) {
                        horarioPartida = dataHoraCompleta.split(" ")[1];
                    }

                    int paradas = trechos.size() - 1;
                    tipoVoo = (paradas == 0) ? "Direto" : paradas + (paradas == 1 ? " parada" : " paradas");
                }

                melhorAtual = new OfertaVoo(preco, companhia, horarioPartida, tipoVoo, linkBusca, null, null);
            }
        }
        return melhorAtual;
    }
}
