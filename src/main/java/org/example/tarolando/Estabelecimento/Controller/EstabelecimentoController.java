package org.example.tarolando.Estabelecimento.Controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Config.AcessoNegadoException;
import org.example.tarolando.Dto.AlterarSenhaRequest;
import org.example.tarolando.Dto.AtualizarEstabelecimentoRequest;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.example.tarolando.Estabelecimento.Service.EstabelecimentoService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    // Tela "Minha conta" do estabelecimento: sem id na URL, o dono vem do token
    @PutMapping("/me")
    public ResponseEntity<EstabelecimentoEntity> atualizarDados(@Valid @RequestBody AtualizarEstabelecimentoRequest dados,
                                                                Authentication auth) {
        return ResponseEntity.ok(estabelecimentoService.atualizarDados(emailDoEstabelecimento(auth), dados));
    }

    @PutMapping("/me/senha")
    public ResponseEntity<Void> alterarSenha(@Valid @RequestBody AlterarSenhaRequest dados, Authentication auth) {
        estabelecimentoService.alterarSenha(emailDoEstabelecimento(auth), dados.senhaAtual(), dados.novaSenha());
        return ResponseEntity.noContent().build();
    }

    // Cliente e estabelecimento são tabelas separadas e podem ter o mesmo email;
    // sem checar o papel, um token de cliente alteraria o estabelecimento homônimo
    private String emailDoEstabelecimento(Authentication auth) {
        boolean ehEstabelecimento = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ESTABELECIMENTO".equals(a.getAuthority()));
        if (!ehEstabelecimento) {
            throw new AcessoNegadoException("Esta operação é exclusiva de estabelecimentos autenticados.");
        }
        return auth.getName();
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
