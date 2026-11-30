package br.edu.ifpb.pweb3.javerna.controller;

import br.edu.ifpb.pweb3.javerna.dto.CavernaEntrada;
import br.edu.ifpb.pweb3.javerna.dto.CavernaSaida;
import br.edu.ifpb.pweb3.javerna.service.CavernaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/cavernas")
public class CavernaController {
    private final CavernaService service;

    public CavernaController(CavernaService service) {
        this.service = service;
    }

    @GetMapping
    public Page<CavernaSaida> listar(@PageableDefault(sort = "id") Pageable pagina) {
        return service.listar(pagina);
    }

    @GetMapping("/{id}")
    public CavernaSaida consultar(@PathVariable Long id) {
        return service.consultar(id);
    }

    @PostMapping
    public ResponseEntity<CavernaSaida> criar(@Valid @RequestBody CavernaEntrada entrada) {
        var caverna = service.criar(entrada);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(caverna.id()).toUri();
        return ResponseEntity.created(uri).body(caverna);
    }



    @PutMapping("/{id}")
    public CavernaSaida atualizar(@PathVariable Long id, @Valid @RequestBody CavernaEntrada entrada) {
        return service.atualizar(id, entrada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
