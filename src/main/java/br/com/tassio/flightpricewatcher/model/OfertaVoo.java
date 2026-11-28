package br.com.tassio.flightpricewatcher.model;

import java.math.BigDecimal;

public record OfertaVoo(
        BigDecimal precoTotal,
        String companhiaAerea,
        String horarioIda,
        String tipoVoo,
        String linkGoogleFlights
) {
}