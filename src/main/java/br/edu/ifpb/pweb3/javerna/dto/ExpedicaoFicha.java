package br.edu.ifpb.pweb3.javerna.dto;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import br.edu.ifpb.pweb3.javerna.model.enums.SituacaoExpedicao;

public record ExpedicaoFicha(Long id, String codigo, String titulo, String objetivo, LocalDateTime inicioPrevisto,
        LocalDateTime terminoPrevisto, BigDecimal orcamentoAprovado, Integer quantidadeMaximaParticipantes,
        SituacaoExpedicao situacao, Long cavernaId) {}
