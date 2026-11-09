package org.example.tarolando.Estabelecimento.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Dto.LoginRequest;
import org.example.tarolando.Config.CredenciaisInvalidasException;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.example.tarolando.Estabelecimento.Repository.EstabelecimentoRepository;
import org.example.tarolando.Estabelecimento.Service.EstabelecimentoService;
import org.example.tarolando.Security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth/estabelecimento")
@RequiredArgsConstructor
public class EstabelecimentoAuthController {

    private final EstabelecimentoRepository estabelecimentoRepository;
    private final EstabelecimentoService estabelecimentoService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // O service descarta o id do corpo: sem isso, mandar o id de uma conta existente
    // fazia o save() sobrescrever email e senha dela, sem precisar de login
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody EstabelecimentoEntity dados) {
        return ResponseEntity.ok(estabelecimentoService.criarEstabelecimento(dados));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest login) {
        EstabelecimentoEntity estab = estabelecimentoRepository.findByEmail(login.email())
                .orElseThrow(() -> new CredenciaisInvalidasException());

        if (!passwordEncoder.matches(login.senha(), estab.getSenhaHash())) {
            throw new CredenciaisInvalidasException();
        }

        String token = jwtService.gerarToken(estab.getEmail(), "ESTABELECIMENTO");
        return ResponseEntity.ok(Map.of("token", token));
    }
}