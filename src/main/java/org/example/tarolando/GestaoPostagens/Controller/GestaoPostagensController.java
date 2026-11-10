package org.example.tarolando.GestaoPostagens.Controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Dto.DuplicarPostagemRequest;
import org.example.tarolando.Dto.PostagemFiltro;
import org.example.tarolando.Dto.PostagemRequest;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.example.tarolando.Estabelecimento.Service.EstabelecimentoService;
import org.example.tarolando.GestaoPostagens.Entity.GestaoPostagensEntity;
import org.example.tarolando.GestaoPostagens.Service.GestaoPostagensService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/postagens")
@RequiredArgsConstructor

public class GestaoPostagensController {

    private final GestaoPostagensService gestaoPostagensService;
    private final EstabelecimentoService estabelecimentoService;

    // Leitura é livre para qualquer usuário autenticado: o cliente precisa ver os eventos.
    // Sem o parâmetro devolve todas as ativas; com ele, só as do estabelecimento informado
    // (incluindo as desativadas, se quem consulta for o próprio estabelecimento)
    @GetMapping("/postagens")
    public ResponseEntity<List<GestaoPostagensEntity>> buscarTodasPostagens(
            @RequestParam(required = false) UUID estabelecimentoId, Principal principal) {
        if (estabelecimentoId == null) {
            return ResponseEntity.ok(gestaoPostagensService.buscarPostagens());
        }
        return ResponseEntity.ok(gestaoPostagensService.buscarPostagensPorEstabelecimento(
                estabelecimentoId, principal.getName()));
    }

    // Feed do cliente: só postagens ativas. Todos os filtros são opcionais e se somam;
    // sem datas, começa de hoje. Ex.: /busca?texto=karaoke&tipo=evento&de=2026-10-24&ate=2026-10-26&precoMax=0
    @GetMapping("/busca")
    public ResponseEntity<List<GestaoPostagensEntity>> buscarComFiltros(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) UUID estabelecimentoId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate,
            @RequestParam(required = false) BigDecimal precoMax) {
        PostagemFiltro filtro = new PostagemFiltro(texto, estabelecimentoId, tipo, de, ate, precoMax);
        return ResponseEntity.ok(gestaoPostagensService.buscarComFiltros(filtro));
    }

    // Opções do filtro "Evento": os tipos que existem hoje nas postagens ativas
    @GetMapping("/tipos")
    public ResponseEntity<List<String>> buscarTipos() {
        return ResponseEntity.ok(gestaoPostagensService.buscarTipos());
    }

    @GetMapping("/postagem/{id}")
    public ResponseEntity<GestaoPostagensEntity> buscarTodasPostagensId(@PathVariable UUID id, Principal principal) {
        return gestaoPostagensService.buscarPostagensId(id, principal.getName())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Escrita é só do estabelecimento dono, resolvido pelo email do token
    @PostMapping("/postagem")
    public ResponseEntity<GestaoPostagensEntity> criarPostagem(@Valid @RequestBody PostagemRequest postagem,
                                                               Principal principal) {
        GestaoPostagensEntity criada = gestaoPostagensService.criarPostagem(postagem, dono(principal));
        URI location = URI.create("/api/postagens/postagem/" + criada.getId());
        return ResponseEntity.created(location).body(criada);
    }

    // Cria uma postagem nova igual à {id} (inclusive a foto), só que na data informada
    @PostMapping("/{id}/duplicar")
    public ResponseEntity<GestaoPostagensEntity> duplicarPostagem(@PathVariable UUID id,
                                                                  @Valid @RequestBody DuplicarPostagemRequest dados,
                                                                  Principal principal) {
        GestaoPostagensEntity copia = gestaoPostagensService.duplicarPostagem(id, dados.data(), dono(principal));
        URI location = URI.create("/api/postagens/postagem/" + copia.getId());
        return ResponseEntity.created(location).body(copia);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarPostagem(@PathVariable UUID id, Principal principal) {
        gestaoPostagensService.deletarPostagemId(id, dono(principal));
        return ResponseEntity.noContent().build(); // noContent = status 204 (requisição sucedida sem corpo da resposta)
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<GestaoPostagensEntity> ativarPostagem(@PathVariable UUID id, Principal principal) {
        return ResponseEntity.ok(gestaoPostagensService.alterarAtivacao(id, true, dono(principal)));
    }

    @PatchMapping("/{id}/desativar")
    public ResponseEntity<GestaoPostagensEntity> desativarPostagem(@PathVariable UUID id, Principal principal) {
        return ResponseEntity.ok(gestaoPostagensService.alterarAtivacao(id, false, dono(principal)));
    }

    // multipart/form-data com o arquivo no campo "foto"; substitui a foto anterior, se houver
    @PostMapping(value = "/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GestaoPostagensEntity> enviarFoto(@PathVariable UUID id,
                                                            @RequestPart("foto") MultipartFile foto,
                                                            Principal principal) {
        return ResponseEntity.ok(gestaoPostagensService.definirFoto(id, foto, dono(principal)));
    }

    @DeleteMapping("/{id}/foto")
    public ResponseEntity<GestaoPostagensEntity> removerFoto(@PathVariable UUID id, Principal principal) {
        return ResponseEntity.ok(gestaoPostagensService.removerFoto(id, dono(principal)));
    }

    @PutMapping("/atualiza/postagem")
    public ResponseEntity<GestaoPostagensEntity> atualizarPostagem(@Valid @RequestBody PostagemRequest postagem,
                                                                   Principal principal) {
        return ResponseEntity.ok(gestaoPostagensService.atualizarPostagem(postagem, dono(principal)));
    }

    private EstabelecimentoEntity dono(Principal principal) {
        return estabelecimentoService.buscarEstabelecimentoLogado(principal.getName());
    }
}
