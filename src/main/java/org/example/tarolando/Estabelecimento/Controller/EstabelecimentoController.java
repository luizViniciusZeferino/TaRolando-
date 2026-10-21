package org.example.tarolando.Estabelecimento.Controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.example.tarolando.Estabelecimento.Service.EstabelecimentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/estabelecimentos")
@RequiredArgsConstructor


public class EstabelecimentoController {
    private final EstabelecimentoService estabelecimentoService;


    @GetMapping("/estabelecimentos")
    public ResponseEntity<List<EstabelecimentoEntity>> buscarTodosEstabelecimentos() {
        return ResponseEntity.ok(estabelecimentoService.buscarEstabelecimentos());
    }

    // O painel usa isto para descobrir qual estabelecimento é o dono da sessão:
    // o JWT carrega só o email, não o id.
    @GetMapping("/me")
    public ResponseEntity<EstabelecimentoEntity> buscarEstabelecimentoLogado(Principal principal) {
        return ResponseEntity.ok(estabelecimentoService.buscarEstabelecimentoLogado(principal.getName()));
    }

    @GetMapping("/estabelecimentos/{id}")
    public ResponseEntity<EstabelecimentoEntity> buscarPorEstabelecimentoId(@PathVariable UUID id) {
        return estabelecimentoService.buscarEstabelecimentoId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/estabelecimento")
    public ResponseEntity<EstabelecimentoEntity> criarEstabelecimento(@Valid @RequestBody EstabelecimentoEntity estabelecimento) {
        EstabelecimentoEntity estabelecimentoEntity = estabelecimentoService.criarEstabelecimento(estabelecimento);
        URI location = URI.create("/api/estabelecimentos/estabelecimentos/" + estabelecimentoEntity.getId());
        return ResponseEntity.created(location).body(estabelecimentoEntity);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarEstabelecimento(@PathVariable UUID id) {
        estabelecimentoService.deletarEstabelecimentoId(id);
        return ResponseEntity.noContent().build(); // noContent = status 204 (requisição sucedida sem corpo da resposta)
    }

    @PutMapping("/atualiza/estabelecimentos")
    public ResponseEntity<EstabelecimentoEntity> atualizarEstabelecimento (@Valid @RequestBody EstabelecimentoEntity estabelecimento) {
        return ResponseEntity.ok(estabelecimentoService.atulizarEstabelecimento(estabelecimento));
    }
}
