package org.example.tarolando.GestaoPostagens.Controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.GestaoPostagens.Entity.GestaoPostagensEntity;
import org.example.tarolando.GestaoPostagens.Service.GestaoPostagensService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/postagens")
@RequiredArgsConstructor

public class GestaoPostagensController {

    private final GestaoPostagensService gestaoPostagensService;

    // Sem o parâmetro devolve todas; com ele, só as do estabelecimento informado
    @GetMapping("/postagens")
    public ResponseEntity<List<GestaoPostagensEntity>> buscarTodasPostagens(
            @RequestParam(required = false) UUID estabelecimentoId) {
        if (estabelecimentoId == null) {
            return ResponseEntity.ok(gestaoPostagensService.buscarPostagens());
        }
        return ResponseEntity.ok(gestaoPostagensService.buscarPostagensPorEstabelecimento(estabelecimentoId));
    }

    @GetMapping("/postagem/{id}")
    public ResponseEntity<GestaoPostagensEntity> buscarTodasPostagensId(@PathVariable UUID id) {
        return gestaoPostagensService.buscarPostagensId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/postagem")
    public ResponseEntity<GestaoPostagensEntity> criarPostagem(@Valid @RequestBody GestaoPostagensEntity postagem) {
        GestaoPostagensEntity gestaoPostagens = gestaoPostagensService.criarPostagem(postagem);
        URI location = URI.create("/api/postagens/tarefa/" + gestaoPostagens.getId());
        return ResponseEntity.created(location).body(gestaoPostagens);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarPostagem(@PathVariable UUID id) {
        gestaoPostagensService.deletarPostagemId(id);
        return ResponseEntity.noContent().build(); // noContent = status 204 (requisição sucedida sem corpo da resposta)
    }

    @PutMapping("/atualiza/postagem")
    public ResponseEntity<GestaoPostagensEntity> atualizarPostagem (@Valid @RequestBody GestaoPostagensEntity postagem) {
        return ResponseEntity.ok(gestaoPostagensService.atualizarPostagem(postagem));
    }
}