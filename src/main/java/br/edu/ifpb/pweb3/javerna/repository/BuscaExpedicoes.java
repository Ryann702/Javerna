package br.edu.ifpb.pweb3.javerna.repository;

import br.edu.ifpb.pweb3.javerna.dto.ExpedicaoFicha;
import br.edu.ifpb.pweb3.javerna.model.enums.SituacaoExpedicao;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

public interface BuscaExpedicoes {
    List<ExpedicaoFicha> buscar(SituacaoExpedicao situacao, LocalDateTime inicio, LocalDateTime fim,
            Long cavernaId, BigDecimal orcamentoMinimo, int pagina, int tamanho);
}
