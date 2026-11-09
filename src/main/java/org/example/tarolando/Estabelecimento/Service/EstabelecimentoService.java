package org.example.tarolando.Estabelecimento.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Config.AcessoNegadoException;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.example.tarolando.Estabelecimento.Repository.EstabelecimentoRepository;
import org.example.tarolando.Storage.FotoStorage;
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

    /**
     * POST sempre cria: o id que venha no corpo é descartado. Sem isso o save()
     * vira merge() de uma linha inexistente e estoura StaleObjectStateException.
     */
    public EstabelecimentoEntity criarEstabelecimento(EstabelecimentoEntity estabelecimento) {
        estabelecimento.setId(null);
        estabelecimento.setCriadoEm(LocalDateTime.now());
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

    /** PUT exige um id existente; caso contrário devolve 404 em vez de 500. */
    public EstabelecimentoEntity atulizarEstabelecimento(EstabelecimentoEntity estabelecimento) {
        UUID id = estabelecimento.getId();
        if (id == null) {
            throw new EntityNotFoundException("Informe o id do estabelecimento que deseja atualizar.");
        }
        EstabelecimentoEntity existente = estabelecimentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Estabelecimento não encontrado: " + id));
        // criadoEm é definido na criação e não deve ser sobrescrito pelo corpo da requisição
        estabelecimento.setCriadoEm(existente.getCriadoEm());
        // A foto só muda pelo endpoint de upload; o fotoUrl do corpo é ignorado
        estabelecimento.setFotoUrl(existente.getFotoUrl());
        return estabelecimentoRepository.save(estabelecimento);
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

    public void deletarEstabelecimentoId(UUID id) {
        EstabelecimentoEntity estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Estabelecimento não encontrado: " + id));
        estabelecimentoRepository.delete(estabelecimento);
        fotoStorage.apagar(estabelecimento.getFotoUrl());
    }

}
