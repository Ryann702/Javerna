package br.edu.ifpb.pweb3.javerna.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CavernaEntrada(
        @NotBlank @Size(max = 120) String nomeOficial,
        @NotBlank @Size(max = 40) String codigoAmbiental,
        @NotBlank @Size(max = 100) String municipio,
        @NotBlank @Pattern(regexp = "[A-Z]{2}") String unidadeFederativa,
        @NotNull @Digits(integer = 6, fraction = 2) BigDecimal altitude,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal extensaoConhecida,
        @NotNull LocalDate dataUltimaInspecao,
        @NotNull Boolean acessoPermitido,
        @NotNull @Valid LocalizacaoEntrada localizacao
) {
    public record LocalizacaoEntrada(
            @NotNull @Digits(integer = 3, fraction = 6)
            @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,
            @NotNull @Digits(integer = 3, fraction = 6)
            @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude,
            @NotBlank @Size(max = 30) String datumGeodesico
    ) {}
}
