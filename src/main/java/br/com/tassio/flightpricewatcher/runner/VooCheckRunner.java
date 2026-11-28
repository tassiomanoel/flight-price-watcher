package br.com.tassio.flightpricewatcher.runner;

import br.com.tassio.flightpricewatcher.config.MonitorProperties;
import br.com.tassio.flightpricewatcher.config.MonitorProperties.IntervaloConfig;
import br.com.tassio.flightpricewatcher.model.OfertaVoo;
import br.com.tassio.flightpricewatcher.service.GoogleFlightsService;
import br.com.tassio.flightpricewatcher.service.TelegramNotifierService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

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
    private final MonitorProperties monitorProperties;

    public VooCheckRunner(
            GoogleFlightsService flightsService,
            TelegramNotifierService telegramService,
            MonitorProperties monitorProperties) {
        this.flightsService = flightsService;
        this.telegramService = telegramService;
        this.monitorProperties = monitorProperties;
    }

    @Override
    public void run(String... args) {
        for (IntervaloConfig intervalo : monitorProperties.getIntervalos()) {
            processarIntervalo(intervalo);
        }
    }

    private void processarIntervalo(IntervaloConfig intervalo) {
        LocalDate inicio = LocalDate.parse(intervalo.getDataInicio());
        LocalDate fim = LocalDate.parse(intervalo.getDataFim());
        int passo = Math.max(1, intervalo.getPassoDias());
        int limiteConsultas = Math.max(1, intervalo.getMaxConsultas());

        log.info("[{}] Varrendo de {} até {} (a cada {} dias, máx. {} consultas)",
                intervalo.getNome(), inicio, fim, passo, limiteConsultas);

        OfertaVoo melhorDoIntervalo = null;
        int consultasFeitas = 0;

        for (LocalDate ida = inicio; !ida.isAfter(fim) && consultasFeitas < limiteConsultas; ida = ida.plusDays(passo)) {
            LocalDate volta = ida.plusDays(intervalo.getDuracaoDias());
            consultasFeitas++;

            Optional<OfertaVoo> ofertaOpt = flightsService.buscarMelhorOferta(
                    intervalo.getOrigem(),
                    intervalo.getDestino(),
                    ida.toString(),
                    volta.toString()
            );

            if (ofertaOpt.isPresent()) {
                OfertaVoo atual = ofertaOpt.get();
                log.info("  -> {} a {}: R$ {} ({})", ida, volta, atual.precoTotal(), atual.companhiaAerea());

                if (melhorDoIntervalo == null || atual.precoTotal().compareTo(melhorDoIntervalo.precoTotal()) < 0) {
                    melhorDoIntervalo = atual;
                }
            }
        }

        if (melhorDoIntervalo == null) {
            log.warn("[{}] Nenhuma oferta encontrada no intervalo.", intervalo.getNome());
            return;
        }

        boolean bateuMeta = melhorDoIntervalo.precoTotal().compareTo(intervalo.getPrecoAlvoBrl()) <= 0;

        if (bateuMeta || monitorProperties.isNotificarSempre()) {
            String status = bateuMeta ? "🔥 *MENOR PREÇO DO PERÍODO ABAIXO DA META!*" : "ℹ️ *Resumo do Período*";
            String msg = String.format(
                    "%s\n" +
                            "📌 *Janela:* %s (%s a %s)\n\n" +
                            "✈️ *Trecho:* %s ⇄ %s\n" +
                            "🛫 *Melhor ida:* %s (saída às %s)\n" +
                            "🛬 *Volta (+%d dias):* %s\n" +
                            "🏢 *Companhia:* %s (%s)\n" +
                            "💰 *Menor valor achado:* R$ %s\n" +
                            "🎯 *Sua meta:* R$ %s\n\n" +
                            "🔗 [Abrir pesquisa no Google Flights](%s)",
                    status,
                    intervalo.getNome(),
                    inicio.format(FORMATO_DATA_BR),
                    fim.format(FORMATO_DATA_BR),
                    intervalo.getOrigem(),
                    intervalo.getDestino(),
                    formatarDataComDiaSemana(melhorDoIntervalo.dataIda()),
                    melhorDoIntervalo.horarioIda(),
                    intervalo.getDuracaoDias(),
                    formatarDataComDiaSemana(melhorDoIntervalo.dataVolta()),
                    melhorDoIntervalo.companhiaAerea(),
                    melhorDoIntervalo.tipoVoo(),
                    melhorDoIntervalo.precoTotal(),
                    intervalo.getPrecoAlvoBrl(),
                    melhorDoIntervalo.linkGoogleFlights()
            );

            telegramService.enviarMensagem(msg);
            log.info("[{}] Resumo enviado para o Telegram após {} consultas!", intervalo.getNome(), consultasFeitas);
        } else {
            log.info("[{}] Menor oferta do período foi R$ {} (acima da meta de R$ {}). Sem notificação.",
                    intervalo.getNome(), melhorDoIntervalo.precoTotal(), intervalo.getPrecoAlvoBrl());
        }
    }

    private String formatarDataComDiaSemana(LocalDate data) {
        String diaSemana = data.getDayOfWeek().getDisplayName(TextStyle.FULL, PT_BR);
        return data.format(FORMATO_DATA_BR) + " (" + diaSemana + ")";
    }
}
