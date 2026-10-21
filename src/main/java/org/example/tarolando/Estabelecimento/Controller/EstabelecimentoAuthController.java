package org.example.tarolando.Estabelecimento.Controller;

import lombok.RequiredArgsConstructor;
import org.example.tarolando.Dto.LoginRequest;
import org.example.tarolando.Config.CredenciaisInvalidasException;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.example.tarolando.Estabelecimento.Repository.EstabelecimentoRepository;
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
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody EstabelecimentoEntity dados) {
        dados.setSenhaHash(passwordEncoder.encode(dados.getSenhaHash()));
        EstabelecimentoEntity salvo = estabelecimentoRepository.save(dados);
        return ResponseEntity.ok(salvo);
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