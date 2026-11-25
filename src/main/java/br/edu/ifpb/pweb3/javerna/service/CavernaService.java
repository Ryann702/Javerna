package br.edu.ifpb.pweb3.javerna.service;

import br.edu.ifpb.pweb3.javerna.dto.CavernaEntrada;
import br.edu.ifpb.pweb3.javerna.dto.CavernaSaida;
import br.edu.ifpb.pweb3.javerna.exception.RecursoNaoEncontradoException;
import br.edu.ifpb.pweb3.javerna.mapper.CavernaMapper;
import br.edu.ifpb.pweb3.javerna.model.entity.Caverna;
import br.edu.ifpb.pweb3.javerna.repository.CavernaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CavernaService {
    private final CavernaRepository repository;
    private final CavernaMapper mapper;

    public CavernaService(CavernaRepository repository, CavernaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Page<CavernaSaida> listar(Pageable pagina) {
        return repository.findAll(pagina).map(mapper::paraSaida);
    }

    public CavernaSaida consultar(Long id) {
        return mapper.paraSaida(buscar(id));
    }

    @Transactional
    public CavernaSaida criar(CavernaEntrada entrada) {
        var caverna = new Caverna();
        mapper.aplicar(entrada, caverna);
        return mapper.paraSaida(repository.save(caverna));
    }

    @Transactional
    public CavernaSaida atualizar(Long id, CavernaEntrada entrada) {
        var caverna = buscar(id);
        mapper.aplicar(entrada, caverna);
        return mapper.paraSaida(caverna);
    }

    @Transactional
    public void remover(Long id) {
        repository.delete(buscar(id));
    }

    private Caverna buscar(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new RecursoNaoEncontradoException("Caverna " + id + " não encontrada."));
    }
}
