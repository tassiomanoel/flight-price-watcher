package br.com.tassio.flightpricewatcher.runner;

import br.com.tassio.flightpricewatcher.model.OfertaVoo;
import br.com.tassio.flightpricewatcher.service.GoogleFlightsService;
import br.com.tassio.flightpricewatcher.service.TelegramNotifierService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Optional;

@Component
public class VooCheckRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(VooCheckRunner.class);
    private static final Locale PT_BR = Locale.of("pt", "BR");
    private static final DateTimeFormatter FORMATO_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final GoogleFlightsService flightsService;
    private final TelegramNotifierService telegramService;

    @Value("${monitor.origem}")
    private String origem;

    @Value("${monitor.destino}")
    private String destino;

    @Value("${monitor.data-ida}")
    private String dataIda;

    @Value("${monitor.data-volta:}")
    private String dataVolta;

    @Value("${monitor.preco-alvo-brl}")
    private BigDecimal precoAlvo;

    @Value("${monitor.notificar-sempre:false}")
    private boolean notificarSempre;

    public VooCheckRunner(GoogleFlightsService flightsService, TelegramNotifierService telegramService) {
        this.flightsService = flightsService;
        this.telegramService = telegramService;
    }

    @Override
    public void run(String... args) {
        log.info("A iniciar consulta de voos {} -> {} (Ida: {} | Volta: {})", origem, destino, dataIda, dataVolta);

        Optional<OfertaVoo> ofertaOpt = flightsService.buscarMelhorOferta(origem, destino, dataIda, dataVolta);

        if (ofertaOpt.isEmpty()) {
            log.warn("Nenhuma oferta encontrada para os parâmetros informados.");
            return;
        }

        OfertaVoo oferta = ofertaOpt.get();
        boolean bateuMeta = oferta.precoTotal().compareTo(precoAlvo) <= 0;

        log.info("Melhor oferta: R$ {} pela {} ({})", oferta.precoTotal(), oferta.companhiaAerea(), oferta.tipoVoo());

        if (bateuMeta || notificarSempre) {
            String status = bateuMeta ? "🔥 *PREÇO ABAIXO DA META!*" : "ℹ️ *Status da Consulta*";
            String idaFormatada = formatarDataComDiaSemana(dataIda);
            String voltaFormatada = (dataVolta != null && !dataVolta.isBlank())
                    ? formatarDataComDiaSemana(dataVolta)
                    : "Somente ida";

            String msg = String.format(
                    "%s\n\n" +
                            "✈️ *Trecho:* %s ⇄ %s\n" +
                            "🛫 *Ida:* %s (saída às %s)\n" +
                            "🛬 *Volta:* %s\n" +
                            "🏢 *Companhia:* %s (%s)\n" +
                            "💰 *Menor valor:* R$ %s\n" +
                            "🎯 *Sua meta:* R$ %s\n\n" +
                            "🔗 [Abrir pesquisa no Google Flights](%s)",
                    status,
                    origem, destino,
                    idaFormatada, oferta.horarioIda(),
                    voltaFormatada,
                    oferta.companhiaAerea(), oferta.tipoVoo(),
                    oferta.precoTotal(),
                    precoAlvo,
                    oferta.linkGoogleFlights()
            );

            telegramService.enviarMensagem(msg);
            log.info("Notificação enviada com sucesso para o Telegram!");
        }
    }

    private String formatarDataComDiaSemana(String dataIso) {
        LocalDate data = LocalDate.parse(dataIso);
        String diaSemana = data.getDayOfWeek().getDisplayName(TextStyle.FULL, PT_BR);
        return data.format(FORMATO_DATA_BR) + " (" + diaSemana + ")";
    }
}
