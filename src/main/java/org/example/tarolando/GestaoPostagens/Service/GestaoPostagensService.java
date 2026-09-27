package org.example.tarolando.GestaoPostagens.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Config.AcessoNegadoException;
import org.example.tarolando.Dto.PostagemRequest;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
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

    /** O dono vem do token, nunca do corpo: o estabelecimento só publica em nome próprio. */
    public GestaoPostagensEntity criarPostagem(PostagemRequest dados, EstabelecimentoEntity dono) {
        GestaoPostagensEntity postagem = new GestaoPostagensEntity();
        copiarCampos(dados, postagem);
        postagem.setEstabelecimento(dono);
        return gestaoPostagensRepository.save(postagem);
    }

    public List<GestaoPostagensEntity> buscarPostagens() {return gestaoPostagensRepository.findAll(); }

    public List<GestaoPostagensEntity> buscarPostagensPorEstabelecimento(UUID estabelecimentoId) {
        return gestaoPostagensRepository.findByEstabelecimentoId(estabelecimentoId);
    }

    public Optional<GestaoPostagensEntity> buscarPostagensId(UUID id){
        return gestaoPostagensRepository.findById(id);
    }

    /** PUT exige um id existente e que a postagem pertença a quem está editando. */
    public GestaoPostagensEntity atualizarPostagem(PostagemRequest dados, EstabelecimentoEntity dono) {
        if (dados.id() == null) {
            throw new EntityNotFoundException("Informe o id da postagem que deseja atualizar.");
        }
        GestaoPostagensEntity postagem = buscarDoDono(dados.id(), dono);
        copiarCampos(dados, postagem);
        return gestaoPostagensRepository.save(postagem);
    }

    public void deletarPostagemId(UUID id, EstabelecimentoEntity dono) {
        gestaoPostagensRepository.delete(buscarDoDono(id, dono));
    }

    /** 404 se a postagem não existe, 403 se existe mas é de outro estabelecimento. */
    private GestaoPostagensEntity buscarDoDono(UUID id, EstabelecimentoEntity dono) {
        GestaoPostagensEntity postagem = gestaoPostagensRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Postagem não encontrada: " + id));

        // getId() no proxy lazy não dispara consulta, então a comparação é barata
        if (!postagem.getEstabelecimento().getId().equals(dono.getId())) {
            throw new AcessoNegadoException("Esta postagem pertence a outro estabelecimento.");
        }
        return postagem;
    }

    private void copiarCampos(PostagemRequest dados, GestaoPostagensEntity postagem) {
        postagem.setTitulo(dados.titulo());
        postagem.setDescricao(dados.descricao());
        postagem.setTipo(dados.tipo());
        postagem.setData(dados.data());
        postagem.setHoraInicio(dados.horaInicio());
        postagem.setHoraFim(dados.horaFim());
    }
}
