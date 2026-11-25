package org.example.tarolando.Cliente.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Cliente.Entity.ClienteEntity;
import org.example.tarolando.Cliente.Service.ClienteService;
import org.example.tarolando.Config.AcessoNegadoException;
import org.example.tarolando.Dto.AlterarSenhaRequest;
import org.example.tarolando.Dto.AtualizarClienteRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Conta do próprio cliente. Não há id na URL: o cliente vem do token,
 * então ninguém consegue ler ou alterar a conta de outra pessoa.
 */
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping("/me")
    public ResponseEntity<ClienteEntity> buscarClienteLogado(Authentication auth) {
        return ResponseEntity.ok(clienteService.buscarClienteLogado(emailDoCliente(auth)));
    }

    @PutMapping("/me")
    public ResponseEntity<ClienteEntity> atualizarCliente(@Valid @RequestBody AtualizarClienteRequest dados,
                                                          Authentication auth) {
        return ResponseEntity.ok(clienteService.atualizarNome(emailDoCliente(auth), dados.nome()));
    }

    @PutMapping("/me/senha")
    public ResponseEntity<Void> alterarSenha(@Valid @RequestBody AlterarSenhaRequest dados, Authentication auth) {
        clienteService.alterarSenha(emailDoCliente(auth), dados.senhaAtual(), dados.novaSenha());
        return ResponseEntity.noContent().build();
    }

    // Cliente e estabelecimento são tabelas separadas e podem ter o mesmo email;
    // sem checar o papel, um token de estabelecimento acessaria a conta de cliente homônima
    private String emailDoCliente(Authentication auth) {
        boolean ehCliente = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CLIENTE".equals(a.getAuthority()));
        if (!ehCliente) {
            throw new AcessoNegadoException("Esta operação é exclusiva de clientes autenticados.");
        }
        return auth.getName();
    }
}
