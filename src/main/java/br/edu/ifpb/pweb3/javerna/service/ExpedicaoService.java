package br.edu.ifpb.pweb3.javerna.service;

import br.edu.ifpb.pweb3.javerna.dto.*;
import br.edu.ifpb.pweb3.javerna.repository.*;
import br.edu.ifpb.pweb3.javerna.model.entity.*;
import br.edu.ifpb.pweb3.javerna.model.enums.SituacaoExpedicao;
import br.edu.ifpb.pweb3.javerna.exception.RecursoNaoEncontradoException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly=true)
public class ExpedicaoService {
    private final ExpedicaoRepository expedicoes;
    private final CavernaRepository cavernas;
    public ExpedicaoService(ExpedicaoRepository expedicoes, CavernaRepository cavernas) {
        this.expedicoes = expedicoes;
        this.cavernas = cavernas;
    }

    public List<ExpedicaoFicha> listar(SituacaoExpedicao situacao, LocalDateTime inicio, LocalDateTime fim,
            Long cavernaId, BigDecimal minimo, int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 100 || (long) pagina*tamanho > Integer.MAX_VALUE
                || (inicio != null && fim != null && fim.isBefore(inicio)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Página ou período inválido.");
        return expedicoes.buscar(situacao, inicio, fim, cavernaId, minimo, pagina, tamanho);
    }

    private Expedicao obter(Long id) {
        return expedicoes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Expedição não encontrada."));
    }

    public ExpedicaoFicha consultar(Long id) { return ficha(obter(id)); }

    @Transactional
    public ExpedicaoFicha salvar(Long id, ExpedicaoEntrada entrada) {
        var e = id == null ? new Expedicao() : obter(id);
        if (entrada.terminoPrevisto().isBefore(entrada.inicioPrevisto()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Término anterior ao início.");
        if (entrada.quantidadeMaximaParticipantes() < e.getParticipacoes().size())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Existem participantes acima do novo limite.");
        var caverna = cavernas.findById(entrada.cavernaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Caverna não encontrada."));
        if (e.getCaverna() != caverna) {
            if (!e.getSetores().isEmpty() || !e.getColetas().isEmpty())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A expedição já possui setores ou coletas.");
            if (e.getCaverna() != null) e.getCaverna().getExpedicoes().remove(e);
            caverna.adicionarExpedicao(e);
        }
        BeanUtils.copyProperties(entrada, e);
        var plano = e.getPlanoSeguranca();
        if (plano == null) {
            plano = new PlanoSeguranca();
            e.definirPlanoSeguranca(plano);
        }
        BeanUtils.copyProperties(entrada.plano(), plano, "mapaRota");
        if (id == null || entrada.plano().mapaRota() != null) {
            validarMapa(entrada.plano().mapaRota());
            plano.setMapaRota(entrada.plano().mapaRota());
        }
        return ficha(expedicoes.save(e));
    }

    private ExpedicaoFicha ficha(Expedicao e) {
        return new ExpedicaoFicha(e.getId(), e.getCodigo(), e.getTitulo(), e.getObjetivo(), e.getInicioPrevisto(),
                e.getTerminoPrevisto(), e.getOrcamentoAprovado(), e.getQuantidadeMaximaParticipantes(),
                e.getSituacao(), e.getCaverna().getId());
    }

    @Transactional
    public void remover(Long id) { expedicoes.delete(obter(id)); }

    @Transactional
    public void guardarMapa(Long id, byte[] mapa) {
        validarMapa(mapa);
        obter(id).getPlanoSeguranca().setMapaRota(mapa);
    }

    private void validarMapa(byte[] mapa) {
        if (mapa == null || mapa.length < 5 || mapa.length > 1048576 ||
                !new String(mapa, 0, 5, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie um mapa PDF de até 1 MiB.");
    }

    public byte[] mapa(Long id) { return obter(id).getPlanoSeguranca().getMapaRota(); }
}
