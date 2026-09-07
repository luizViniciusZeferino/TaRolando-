package org.example.tarolando.GestaoPostagens.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Estabelecimento.Repository.EstabelecimentoRepository;
import org.example.tarolando.GestaoPostagens.Entity.GestaoPostagensEntity;
import org.example.tarolando.GestaoPostagens.Repository.GestaoPostagensRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class GestaoPostagensService {
    private final GestaoPostagensRepository gestaoPostagensRepository;
    private final EstabelecimentoRepository estabelecimentoRepository;

    /** POST sempre cria: o id que venha no corpo é descartado (mesmo motivo do estabelecimento). */
    public GestaoPostagensEntity criarPostagem (GestaoPostagensEntity postagem) {
        postagem.setId(null);
        validarEstabelecimento(postagem);
        return gestaoPostagensRepository.save(postagem);
    }

    public List<GestaoPostagensEntity> buscarPostagens() {return gestaoPostagensRepository.findAll(); }

    public List<GestaoPostagensEntity> buscarPostagensPorEstabelecimento(UUID estabelecimentoId) {
        return gestaoPostagensRepository.findByEstabelecimentoId(estabelecimentoId);
    }

    public Optional<GestaoPostagensEntity> buscarPostagensId(UUID id){
        return gestaoPostagensRepository.findById(id);
    }

    /** PUT exige um id existente; caso contrário devolve 404 em vez de 500. */
    public GestaoPostagensEntity atualizarPostagem(GestaoPostagensEntity postagem) {
        UUID id = postagem.getId();
        if (id == null) {
            throw new EntityNotFoundException("Informe o id da postagem que deseja atualizar.");
        }
        if (!gestaoPostagensRepository.existsById(id)) {
            throw new EntityNotFoundException("Postagem não encontrada: " + id);
        }
        validarEstabelecimento(postagem);
        return gestaoPostagensRepository.save(postagem);
    }

    public void deletarPostagemId(UUID id) {
        if (!gestaoPostagensRepository.existsById(id)) {
            throw new EntityNotFoundException("Postagem não encontrada: " + id);
        }
        gestaoPostagensRepository.deleteById(id);
    }

    /** Falha cedo com 404 legível quando o estabelecimento informado não existe. */
    private void validarEstabelecimento(GestaoPostagensEntity postagem) {
        UUID estabelecimentoId = postagem.getEstabelecimento() == null
                ? null : postagem.getEstabelecimento().getId();
        if (estabelecimentoId == null) {
            throw new EntityNotFoundException("Informe estabelecimento.id no corpo da requisição.");
        }
        if (!estabelecimentoRepository.existsById(estabelecimentoId)) {
            throw new EntityNotFoundException("Estabelecimento não encontrado: " + estabelecimentoId);
        }
    }
}
