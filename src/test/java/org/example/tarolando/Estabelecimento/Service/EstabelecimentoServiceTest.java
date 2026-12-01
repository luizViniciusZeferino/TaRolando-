package org.example.tarolando.Estabelecimento.Service;

import org.example.tarolando.Config.ParametroInvalidoException;
import org.example.tarolando.Dto.AtualizarEstabelecimentoRequest;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.example.tarolando.Estabelecimento.Repository.EstabelecimentoRepository;
import org.example.tarolando.Storage.FotoStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EstabelecimentoServiceTest {

    private static final String EMAIL = "bar@teste.com";

    @Mock
    private EstabelecimentoRepository repository;
    @Mock
    private FotoStorage fotoStorage;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EstabelecimentoService service;

    private EstabelecimentoEntity existente;

    @BeforeEach
    void setUp() {
        existente = new EstabelecimentoEntity();
        existente.setNome("Bar Antigo");
        existente.setEmail(EMAIL);
        existente.setSenhaHash("hash-antigo");
        existente.setFotoUrl("https://foto/antiga.jpg");
        existente.setCategoria("bar");
        existente.setEndereco("Rua A, 1");
        existente.setTelefone("(16) 1111-1111");
        when(repository.findByEmail(EMAIL)).thenReturn(Optional.of(existente));
    }

    @Test
    void atualizarDados_trocaSoOsCamposEditaveis() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        EstabelecimentoEntity salvo = service.atualizarDados(EMAIL,
                new AtualizarEstabelecimentoRequest("  Bar Novo  ", "restaurante", "Rua B, 2", "(16) 2222-2222"));

        assertEquals("Bar Novo", salvo.getNome());
        assertEquals("restaurante", salvo.getCategoria());
        assertEquals("Rua B, 2", salvo.getEndereco());
        assertEquals("(16) 2222-2222", salvo.getTelefone());
        assertEquals(EMAIL, salvo.getEmail());
        assertEquals("hash-antigo", salvo.getSenhaHash());
        assertEquals("https://foto/antiga.jpg", salvo.getFotoUrl());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void atualizarDados_campoVazioViraNull() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        EstabelecimentoEntity salvo = service.atualizarDados(EMAIL,
                new AtualizarEstabelecimentoRequest("Bar", "   ", "", null));

        assertNull(salvo.getCategoria());
        assertNull(salvo.getEndereco());
        assertNull(salvo.getTelefone());
    }

    @Test
    void alterarSenha_comSenhaAtualCorreta_salvaHash() {
        when(passwordEncoder.matches("atual123", "hash-antigo")).thenReturn(true);
        when(passwordEncoder.encode("nova456")).thenReturn("hash-novo");

        service.alterarSenha(EMAIL, "atual123", "nova456");

        assertEquals("hash-novo", existente.getSenhaHash());
        verify(repository).save(existente);
    }

    @Test
    void alterarSenha_comSenhaAtualErrada_lanca400() {
        when(passwordEncoder.matches("errada", "hash-antigo")).thenReturn(false);

        assertThrows(ParametroInvalidoException.class,
                () -> service.alterarSenha(EMAIL, "errada", "nova456"));

        assertEquals("hash-antigo", existente.getSenhaHash());
        verify(repository, never()).save(any());
    }
}
