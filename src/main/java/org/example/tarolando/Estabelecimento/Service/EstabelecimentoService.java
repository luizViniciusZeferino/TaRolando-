package org.example.tarolando.Estabelecimento.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Config.AcessoNegadoException;
import org.example.tarolando.Config.ParametroInvalidoException;
import org.example.tarolando.Dto.AtualizarEstabelecimentoRequest;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.example.tarolando.Estabelecimento.Repository.EstabelecimentoRepository;
import org.example.tarolando.Storage.FotoStorage;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class EstabelecimentoService {

    private final EstabelecimentoRepository estabelecimentoRepository;
    private final FotoStorage fotoStorage;
    private final PasswordEncoder passwordEncoder;

    /**
     * Usado pelo /auth/estabelecimento/register. Sempre cria: o id que venha no corpo é
     * descartado. Sem isso o save() vira merge(): com o id de uma conta existente ele
     * sobrescreve email e senha dela; com um id inexistente estoura StaleObjectStateException.
     */
    public EstabelecimentoEntity criarEstabelecimento(EstabelecimentoEntity estabelecimento) {
        estabelecimento.setId(null);
        estabelecimento.setCriadoEm(LocalDateTime.now());
        // O campo chega com a senha pura
        estabelecimento.setSenhaHash(passwordEncoder.encode(estabelecimento.getSenhaHash()));
        return estabelecimentoRepository.save(estabelecimento);
    }

    public List<EstabelecimentoEntity> buscarEstabelecimentos() {return estabelecimentoRepository.findAll();}

    /**
     * Resolve o estabelecimento dono da sessão a partir do email do token.
     * Um token de cliente não corresponde a nenhum estabelecimento, então cai em 403.
     */
    public EstabelecimentoEntity buscarEstabelecimentoLogado(String email) {
        return estabelecimentoRepository.findByEmail(email)
                .orElseThrow(() -> new AcessoNegadoException(
                        "Esta operação é exclusiva de estabelecimentos autenticados."));
    }

    public Optional<EstabelecimentoEntity> buscarEstabelecimentoId(UUID id){
        return estabelecimentoRepository.findById(id);
    }

    /**
     * PUT exige um id existente (404 se não houver) e que ele seja o do estabelecimento
     * logado (403 se for de outro, ou se quem chama é cliente).
     */
    public EstabelecimentoEntity atulizarEstabelecimento(EstabelecimentoEntity estabelecimento, String emailLogado) {
        UUID id = estabelecimento.getId();
        if (id == null) {
            throw new EntityNotFoundException("Informe o id do estabelecimento que deseja atualizar.");
        }
        EstabelecimentoEntity existente = buscarDoDono(id, emailLogado);
        // criadoEm é definido na criação e não deve ser sobrescrito pelo corpo da requisição
        estabelecimento.setCriadoEm(existente.getCriadoEm());
        // A foto só muda pelo endpoint de upload; o fotoUrl do corpo é ignorado
        estabelecimento.setFotoUrl(existente.getFotoUrl());
        // O campo chega com a senha pura; sem isto ela ia para o banco em texto e o login parava de funcionar
        estabelecimento.setSenhaHash(passwordEncoder.encode(estabelecimento.getSenhaHash()));
        return estabelecimentoRepository.save(estabelecimento);
    }

    /** Tela "Minha conta": troca só os dados do local; email, senha e foto ficam como estão. */
    public EstabelecimentoEntity atualizarDados(String email, AtualizarEstabelecimentoRequest dados) {
        EstabelecimentoEntity estabelecimento = buscarEstabelecimentoLogado(email);
        estabelecimento.setNome(dados.nome().trim());
        estabelecimento.setCategoria(textoOuNulo(dados.categoria()));
        estabelecimento.setEndereco(textoOuNulo(dados.endereco()));
        estabelecimento.setTelefone(textoOuNulo(dados.telefone()));
        return estabelecimentoRepository.save(estabelecimento);
    }

    /**
     * Senha atual errada responde 400, não 401: o front trata 401 como sessão
     * expirada e deslogaria o estabelecimento por um simples erro de digitação.
     */
    public void alterarSenha(String email, String senhaAtual, String novaSenha) {
        EstabelecimentoEntity estabelecimento = buscarEstabelecimentoLogado(email);
        if (!passwordEncoder.matches(senhaAtual, estabelecimento.getSenhaHash())) {
            throw new ParametroInvalidoException("A senha atual está incorreta.");
        }
        estabelecimento.setSenhaHash(passwordEncoder.encode(novaSenha));
        estabelecimentoRepository.save(estabelecimento);
    }

    // Campo opcional apagado no formulário chega como "": vira null para não guardar texto vazio
    private static String textoOuNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    /** Troca a foto: a nova é salva antes de apagar a antiga, para não ficar sem nenhuma se o upload falhar. */
    public EstabelecimentoEntity definirFoto(String email, MultipartFile foto) {
        EstabelecimentoEntity estabelecimento = buscarEstabelecimentoLogado(email);
        String fotoAntiga = estabelecimento.getFotoUrl();
        estabelecimento.setFotoUrl(fotoStorage.salvar(foto, FotoStorage.PASTA_ESTABELECIMENTOS));
        EstabelecimentoEntity salvo = estabelecimentoRepository.save(estabelecimento);
        fotoStorage.apagar(fotoAntiga);
        return salvo;
    }

    public EstabelecimentoEntity removerFoto(String email) {
        EstabelecimentoEntity estabelecimento = buscarEstabelecimentoLogado(email);
        String fotoAntiga = estabelecimento.getFotoUrl();
        estabelecimento.setFotoUrl(null);
        EstabelecimentoEntity salvo = estabelecimentoRepository.save(estabelecimento);
        fotoStorage.apagar(fotoAntiga);
        return salvo;
    }

    public void deletarEstabelecimentoId(UUID id, String emailLogado) {
        EstabelecimentoEntity estabelecimento = buscarDoDono(id, emailLogado);
        estabelecimentoRepository.delete(estabelecimento);
        fotoStorage.apagar(estabelecimento.getFotoUrl());
    }

    /** 404 se o estabelecimento não existe, 403 se existe mas não é o da sessão. */
    private EstabelecimentoEntity buscarDoDono(UUID id, String emailLogado) {
        EstabelecimentoEntity estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Estabelecimento não encontrado: " + id));
        if (!estabelecimento.getId().equals(buscarEstabelecimentoLogado(emailLogado).getId())) {
            throw new AcessoNegadoException("Você só pode alterar ou excluir o seu próprio estabelecimento.");
        }
        return estabelecimento;
    }

}
