package org.example.tarolando.Cliente.Service;

import lombok.RequiredArgsConstructor;
import org.example.tarolando.Cliente.Entity.ClienteEntity;
import org.example.tarolando.Cliente.Repository.ClienteRepository;
import org.example.tarolando.Config.AcessoNegadoException;
import org.example.tarolando.Config.ParametroInvalidoException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Configurações da conta do cliente logado, sempre resolvido pelo email do token. */
@RequiredArgsConstructor
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteEntity buscarClienteLogado(String email) {
        return clienteRepository.findByEmail(email)
                .orElseThrow(() -> new AcessoNegadoException(
                        "Esta operação é exclusiva de clientes autenticados."));
    }

    public ClienteEntity atualizarNome(String email, String nome) {
        ClienteEntity cliente = buscarClienteLogado(email);
        cliente.setNome(nome.trim());
        return clienteRepository.save(cliente);
    }

    /**
     * Senha atual errada responde 400, não 401: o front trata 401 como sessão
     * expirada e deslogaria o cliente por um simples erro de digitação.
     */
    public void alterarSenha(String email, String senhaAtual, String novaSenha) {
        ClienteEntity cliente = buscarClienteLogado(email);
        if (!passwordEncoder.matches(senhaAtual, cliente.getSenhaHash())) {
            throw new ParametroInvalidoException("A senha atual está incorreta.");
        }
        cliente.setSenhaHash(passwordEncoder.encode(novaSenha));
        clienteRepository.save(cliente);
    }
}
