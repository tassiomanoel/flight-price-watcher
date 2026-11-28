package br.com.tassio.flightpricewatcher.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OfertaVoo(
        BigDecimal precoTotal,
        String companhiaAerea,
        String horarioIda,
        String tipoVoo,
        String linkGoogleFlights,
        LocalDate dataIda,
        LocalDate dataVolta
) {
    public OfertaVoo comDatas(LocalDate ida, LocalDate volta) {
        return new OfertaVoo(precoTotal, companhiaAerea, horarioIda, tipoVoo, linkGoogleFlights, ida, volta);
    }
}