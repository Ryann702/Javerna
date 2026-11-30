package br.edu.ifpb.pweb3.javerna.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import br.edu.ifpb.pweb3.javerna.model.enums.SituacaoExpedicao;

public record ExpedicaoEntrada(@NotBlank @Size(max=40) String codigo, @NotBlank @Size(max=150) String titulo,
        @NotBlank @Size(max=2000) String objetivo, @NotNull LocalDateTime inicioPrevisto,
        @NotNull LocalDateTime terminoPrevisto, @NotNull @PositiveOrZero @Digits(integer=12,fraction=2) BigDecimal orcamentoAprovado,
        @NotNull @Positive Integer quantidadeMaximaParticipantes, @NotNull SituacaoExpedicao situacao,
        @NotNull @Positive Long cavernaId, @NotNull @Valid Plano plano) {
    public record Plano(@NotBlank @Size(max=2000) String procedimentosEvacuacao,
            @NotBlank @Size(max=200) String pontoExternoEncontro, @NotNull @Positive Integer tempoMaximoSemComunicacao,
            @NotBlank @Size(max=20) String telefoneEmergencia, @NotNull Boolean necessitaEquipeMedica,
            @Size(max=1048576) byte[] mapaRota) {}
}
