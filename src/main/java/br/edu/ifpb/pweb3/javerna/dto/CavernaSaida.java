package br.edu.ifpb.pweb3.javerna.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CavernaSaida(
        Long id, String nomeOficial, String codigoAmbiental, String municipio,
        String unidadeFederativa, BigDecimal altitude, BigDecimal extensaoConhecida,
        LocalDate dataUltimaInspecao, boolean acessoPermitido, LocalizacaoSaida localizacao
) {
    public record LocalizacaoSaida(BigDecimal latitude, BigDecimal longitude, String datumGeodesico) {}
}
