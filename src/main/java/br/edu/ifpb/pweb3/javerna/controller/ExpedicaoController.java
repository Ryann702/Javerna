package br.edu.ifpb.pweb3.javerna.controller;

import br.edu.ifpb.pweb3.javerna.dto.*;
import br.edu.ifpb.pweb3.javerna.service.ExpedicaoService;
import br.edu.ifpb.pweb3.javerna.model.enums.SituacaoExpedicao;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/expedicoes")
public class ExpedicaoController {
    private final ExpedicaoService service;
    public ExpedicaoController(ExpedicaoService service) { this.service = service; }

    @GetMapping
    public List<ExpedicaoFicha> listar(@RequestParam(required=false) SituacaoExpedicao situacao,
            @RequestParam(required=false) LocalDateTime inicio, @RequestParam(required=false) LocalDateTime fim,
            @RequestParam(required=false) Long cavernaId, @RequestParam(required=false) BigDecimal orcamentoMinimo,
            @RequestParam(defaultValue="0") int pagina, @RequestParam(defaultValue="20") int tamanho) {
        return service.listar(situacao, inicio, fim, cavernaId, orcamentoMinimo, pagina, tamanho);
    }

    @GetMapping("/{id}")
    public ExpedicaoFicha consultar(@PathVariable Long id) { return service.consultar(id); }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<ExpedicaoFicha> criar(@Valid @RequestBody ExpedicaoEntrada entrada) {
        var e = service.salvar(null, entrada);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(e.id()).toUri();
        return ResponseEntity.created(uri).body(e);
    }

    @PutMapping("/{id}")
    public ExpedicaoFicha atualizar(@PathVariable Long id, @Valid @RequestBody ExpedicaoEntrada entrada) {
        return service.salvar(id, entrada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value="/{id}/mapa", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> enviarMapa(@PathVariable Long id, @RequestParam MultipartFile arquivo)
            throws java.io.IOException {
        service.guardarMapa(id, arquivo.getBytes());
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value="/{id}/mapa", produces=MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> baixarMapa(@PathVariable Long id) {
        return ResponseEntity.ok().header("Content-Disposition", "attachment; filename=mapa.pdf").body(service.mapa(id));
    }
}
