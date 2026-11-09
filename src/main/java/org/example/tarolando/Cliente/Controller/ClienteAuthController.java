package org.example.tarolando.Cliente.Controller;

import jakarta.validation.Valid;
import org.example.tarolando.Cliente.Entity.ClienteEntity;
import org.example.tarolando.Cliente.Repository.ClienteRepository;
import org.example.tarolando.Dto.LoginRequest;
import org.example.tarolando.Config.CredenciaisInvalidasException;
import org.example.tarolando.Security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/auth/cliente")
@RequiredArgsConstructor
public class ClienteAuthController {

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody ClienteEntity dados) {
        // Cadastro sempre cria: sem descartar o id do corpo, mandar o id de uma conta
        // existente fazia o save() sobrescrever email e senha dela, sem precisar de login
        dados.setId(null);
        dados.setCriadoEm(LocalDateTime.now());
        dados.setSenhaHash(passwordEncoder.encode(dados.getSenhaHash()));
        ClienteEntity salvo = clienteRepository.save(dados);
        return ResponseEntity.ok(salvo);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest login) {
        ClienteEntity cliente = clienteRepository.findByEmail(login.email())
                .orElseThrow(() -> new CredenciaisInvalidasException());

        if (!passwordEncoder.matches(login.senha(), cliente.getSenhaHash())) {
            throw new CredenciaisInvalidasException();
        }

        String token = jwtService.gerarToken(cliente.getEmail(), "CLIENTE");
        return ResponseEntity.ok(Map.of("token", token));
    }
}