package br.edu.ifpb.pweb3.javerna.repository;

import br.edu.ifpb.pweb3.javerna.dto.ExpedicaoFicha;
import br.edu.ifpb.pweb3.javerna.model.entity.Expedicao;
import br.edu.ifpb.pweb3.javerna.model.enums.SituacaoExpedicao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.*;

public class BuscaExpedicoesImpl implements BuscaExpedicoes {
    private final EntityManager em;
    public BuscaExpedicoesImpl(EntityManager em) { this.em = em; }

    public List<ExpedicaoFicha> buscar(SituacaoExpedicao situacao, LocalDateTime inicio, LocalDateTime fim,
            Long cavernaId, BigDecimal orcamentoMinimo, int pagina, int tamanho) {
        var cb = em.getCriteriaBuilder();
        var consulta = cb.createQuery(ExpedicaoFicha.class);
        var e = consulta.from(Expedicao.class);
        var caverna = e.join("caverna");
        var filtros = new ArrayList<Predicate>();
        if (situacao != null) filtros.add(cb.equal(e.get("situacao"), situacao));
        if (inicio != null) filtros.add(cb.greaterThanOrEqualTo(e.get("inicioPrevisto"), inicio));
        if (fim != null) filtros.add(cb.lessThanOrEqualTo(e.get("inicioPrevisto"), fim));
        if (cavernaId != null) filtros.add(cb.equal(caverna.get("id"), cavernaId));
        if (orcamentoMinimo != null) filtros.add(cb.ge(e.get("orcamentoAprovado"), orcamentoMinimo));
        consulta.select(cb.construct(ExpedicaoFicha.class, e.get("id"), e.get("codigo"), e.get("titulo"),
                e.get("objetivo"), e.get("inicioPrevisto"), e.get("terminoPrevisto"), e.get("orcamentoAprovado"),
                e.get("quantidadeMaximaParticipantes"), e.get("situacao"), caverna.get("id")))
                .where(filtros.toArray(Predicate[]::new)).orderBy(cb.asc(e.get("id")));
        return em.createQuery(consulta).setFirstResult(pagina * tamanho).setMaxResults(tamanho).getResultList();
    }
}
