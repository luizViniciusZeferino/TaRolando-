package org.example.tarolando.GestaoPostagens.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.tarolando.Config.AcessoNegadoException;
import org.example.tarolando.Config.ParametroInvalidoException;
import org.example.tarolando.Dto.PostagemFiltro;
import org.example.tarolando.Dto.PostagemRequest;
import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.example.tarolando.Estabelecimento.Repository.EstabelecimentoRepository;
import org.example.tarolando.GestaoPostagens.Entity.GestaoPostagensEntity;
import org.example.tarolando.GestaoPostagens.Repository.GestaoPostagensRepository;
import org.example.tarolando.GestaoPostagens.Repository.PostagemSpecs;
import org.example.tarolando.Storage.FotoStorage;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class GestaoPostagensService {
    private final GestaoPostagensRepository gestaoPostagensRepository;
    private final EstabelecimentoRepository estabelecimentoRepository;
    private final FotoStorage fotoStorage;

    public GestaoPostagensEntity criarPostagem(PostagemRequest dados, EstabelecimentoEntity dono) {
        GestaoPostagensEntity postagem = new GestaoPostagensEntity();
        copiarCampos(dados, postagem);
        postagem.setEstabelecimento(dono);
        return gestaoPostagensRepository.save(postagem);
    }

    public List<GestaoPostagensEntity> buscarPostagens() {return gestaoPostagensRepository.findByAtivaTrue(); }

    /** Busca pública: só postagens ativas, das mais próximas para as mais distantes. */
    public List<GestaoPostagensEntity> buscarComFiltros(PostagemFiltro filtro) {
        if (filtro.de() != null && filtro.ate() != null && filtro.de().isAfter(filtro.ate())) {
            throw new ParametroInvalidoException("A data inicial ('de') não pode ser depois da final ('ate').");
        }
        if (filtro.precoMax() != null && filtro.precoMax().signum() < 0) {
            throw new ParametroInvalidoException("precoMax não pode ser negativo.");
        }
        // Sem nenhuma data, esconde o que já passou: o feed é do que ainda vai rolar
        if (filtro.de() == null && filtro.ate() == null) {
            filtro = new PostagemFiltro(filtro.texto(), filtro.estabelecimentoId(), filtro.tipo(),
                    LocalDate.now(), null, filtro.precoMax());
        }
        return gestaoPostagensRepository.findAll(PostagemSpecs.busca(filtro),
                Sort.by("data", "horaInicio"));
    }

    public List<String> buscarTipos() {
        return gestaoPostagensRepository.findTiposDasPostagensAtivas();
    }

    /** O próprio estabelecimento vê também as desativadas; os demais só as ativas. */
    public List<GestaoPostagensEntity> buscarPostagensPorEstabelecimento(UUID estabelecimentoId, String emailLogado) {
        if (ehDono(estabelecimentoId, emailLogado)) {
            return gestaoPostagensRepository.findByEstabelecimentoId(estabelecimentoId);
        }
        return gestaoPostagensRepository.findByEstabelecimentoIdAndAtivaTrue(estabelecimentoId);
    }

    /** Postagem desativada responde 404 para quem não é o dono. */
    public Optional<GestaoPostagensEntity> buscarPostagensId(UUID id, String emailLogado){
        return gestaoPostagensRepository.findById(id)
                .filter(p -> p.isAtiva() || ehDono(p.getEstabelecimento().getId(), emailLogado));
    }

    public GestaoPostagensEntity atualizarPostagem(PostagemRequest dados, EstabelecimentoEntity dono) {
        if (dados.id() == null) {
            throw new EntityNotFoundException("Informe o id da postagem que deseja atualizar.");
        }
        GestaoPostagensEntity postagem = buscarDoDono(dados.id(), dono);
        copiarCampos(dados, postagem);
        return gestaoPostagensRepository.save(postagem);
    }

    /**
     * A cópia nasce ativa e com um arquivo de foto próprio: se as duas apontassem para o mesmo
     * arquivo, excluir ou trocar a foto de uma apagaria a da outra.
     */
    public GestaoPostagensEntity duplicarPostagem(UUID id, LocalDate novaData, EstabelecimentoEntity dono) {
        GestaoPostagensEntity original = buscarDoDono(id, dono);

        GestaoPostagensEntity copia = new GestaoPostagensEntity();
        copia.setEstabelecimento(original.getEstabelecimento());
        copia.setTitulo(original.getTitulo());
        copia.setDescricao(original.getDescricao());
        copia.setTipo(original.getTipo());
        copia.setData(novaData);
        copia.setHoraInicio(original.getHoraInicio());
        copia.setHoraFim(original.getHoraFim());
        copia.setPreco(original.getPreco());
        copia.setFotoUrl(fotoStorage.copiar(original.getFotoUrl(), FotoStorage.PASTA_POSTAGENS));

        try {
            return gestaoPostagensRepository.save(copia);
        } catch (RuntimeException e) {
            // Não deixa a foto copiada órfã no bucket se a postagem não chegou a ser salva
            if (copia.getFotoUrl() != null && !copia.getFotoUrl().equals(original.getFotoUrl())) {
                fotoStorage.apagar(copia.getFotoUrl());
            }
            throw e;
        }
    }

    public GestaoPostagensEntity alterarAtivacao(UUID id, boolean ativa, EstabelecimentoEntity dono) {
        GestaoPostagensEntity postagem = buscarDoDono(id, dono);
        postagem.setAtiva(ativa);
        return gestaoPostagensRepository.save(postagem);
    }

    /** Troca a foto: a nova é salva antes de apagar a antiga, para não ficar sem nenhuma se o upload falhar. */
    public GestaoPostagensEntity definirFoto(UUID id, MultipartFile foto, EstabelecimentoEntity dono) {
        GestaoPostagensEntity postagem = buscarDoDono(id, dono);
        String fotoAntiga = postagem.getFotoUrl();
        postagem.setFotoUrl(fotoStorage.salvar(foto, FotoStorage.PASTA_POSTAGENS));
        GestaoPostagensEntity salva = gestaoPostagensRepository.save(postagem);
        fotoStorage.apagar(fotoAntiga);
        return salva;
    }

    public GestaoPostagensEntity removerFoto(UUID id, EstabelecimentoEntity dono) {
        GestaoPostagensEntity postagem = buscarDoDono(id, dono);
        String fotoAntiga = postagem.getFotoUrl();
        postagem.setFotoUrl(null);
        GestaoPostagensEntity salva = gestaoPostagensRepository.save(postagem);
        fotoStorage.apagar(fotoAntiga);
        return salva;
    }

    public void deletarPostagemId(UUID id, EstabelecimentoEntity dono) {
        GestaoPostagensEntity postagem = buscarDoDono(id, dono);
        gestaoPostagensRepository.delete(postagem);
        fotoStorage.apagar(postagem.getFotoUrl());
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

    private boolean ehDono(UUID estabelecimentoId, String emailLogado) {
        return estabelecimentoRepository.findByEmail(emailLogado)
                .map(e -> e.getId().equals(estabelecimentoId))
                .orElse(false);
    }

    private void copiarCampos(PostagemRequest dados, GestaoPostagensEntity postagem) {
        postagem.setTitulo(dados.titulo());
        postagem.setDescricao(dados.descricao());
        postagem.setTipo(dados.tipo());
        postagem.setData(dados.data());
        postagem.setHoraInicio(dados.horaInicio());
        postagem.setHoraFim(dados.horaFim());
        postagem.setPreco(dados.preco());
    }
}
