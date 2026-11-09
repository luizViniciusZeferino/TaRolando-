package org.example.tarolando.Estabelecimento.Controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.example.tarolando.Estabelecimento.Service.EstabelecimentoService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    // multipart/form-data com o arquivo no campo "foto"; substitui a foto anterior, se houver
    @PostMapping(value = "/me/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EstabelecimentoEntity> enviarFoto(@RequestPart("foto") MultipartFile foto, Principal principal) {
        return ResponseEntity.ok(estabelecimentoService.definirFoto(principal.getName(), foto));
    }

    @DeleteMapping("/me/foto")
    public ResponseEntity<EstabelecimentoEntity> removerFoto(Principal principal) {
        return ResponseEntity.ok(estabelecimentoService.removerFoto(principal.getName()));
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

    // Só o próprio estabelecimento logado pode se excluir ou se atualizar (403 para os demais)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarEstabelecimento(@PathVariable UUID id, Principal principal) {
        estabelecimentoService.deletarEstabelecimentoId(id, principal.getName());
        return ResponseEntity.noContent().build(); // noContent = status 204 (requisição sucedida sem corpo da resposta)
    }

    @PutMapping("/atualiza/estabelecimentos")
    public ResponseEntity<EstabelecimentoEntity> atualizarEstabelecimento (@Valid @RequestBody EstabelecimentoEntity estabelecimento,
                                                                           Principal principal) {
        return ResponseEntity.ok(estabelecimentoService.atulizarEstabelecimento(estabelecimento, principal.getName()));
    }
}
