package br.com.tassio.flightpricewatcher.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class TelegramNotifierService {
    private final RestClient restClient;
    private final String botToken;
    private final List<String> chatIds;

    public TelegramNotifierService(
            @Value("${telegram.bot-token}") String botToken,
            @Value("${telegram.chat-ids}") String chatIdsRaw) {
        this.restClient = RestClient.create();
        this.botToken = botToken;
        this.chatIds = Arrays.stream(chatIdsRaw.split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .toList();
    }

    public void enviarMensagem(String texto) {
        String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";

        for (String chatId : chatIds) {
            restClient.post()
                    .uri(url)
                    .body(Map.of(
                            "chat_id", chatId,
                            "text", texto,
                            "parse_mode", "Markdown"
                    ))
                    .retrieve()
                    .toBodilessEntity();
        }
    }
}