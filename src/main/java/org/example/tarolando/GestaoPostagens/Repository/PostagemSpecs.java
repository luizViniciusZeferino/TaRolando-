package org.example.tarolando.GestaoPostagens.Repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.example.tarolando.Dto.PostagemFiltro;
import org.example.tarolando.GestaoPostagens.Entity.GestaoPostagensEntity;
import org.springframework.data.jpa.domain.Specification;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Monta a consulta da busca pública: só postagens ativas, mais os filtros que vierem preenchidos. */
public final class PostagemSpecs {

    private PostagemSpecs() {
    }

    public static Specification<GestaoPostagensEntity> busca(PostagemFiltro filtro) {
        return (root, query, cb) -> {
            // Traz o estabelecimento na mesma consulta: o card mostra o nome dele,
            // e sem o fetch seria um SELECT extra por postagem.
            // Na consulta de contagem (paginação) o fetch não é permitido, então só entra na de dados.
            if (query.getResultType() != Long.class) {
                root.fetch("estabelecimento", JoinType.INNER);
            }

            List<Predicate> condicoes = new ArrayList<>();
            condicoes.add(cb.isTrue(root.get("ativa")));

            if (filtro.texto() != null && !filtro.texto().isBlank()) {
                String padrao = "%" + escaparLike(normalizar(filtro.texto().trim())) + "%";
                condicoes.add(cb.or(
                        cb.like(semAcento(cb, root.get("titulo")), padrao, '\\'),
                        cb.like(semAcento(cb, root.get("descricao")), padrao, '\\')
                ));
            }
            if (filtro.estabelecimentoId() != null) {
                condicoes.add(cb.equal(root.get("estabelecimento").get("id"), filtro.estabelecimentoId()));
            }
            if (filtro.tipo() != null && !filtro.tipo().isBlank()) {
                condicoes.add(cb.equal(cb.lower(root.get("tipo")), filtro.tipo().trim().toLowerCase(Locale.ROOT)));
            }
            if (filtro.de() != null) {
                condicoes.add(cb.greaterThanOrEqualTo(root.get("data"), filtro.de()));
            }
            if (filtro.ate() != null) {
                condicoes.add(cb.lessThanOrEqualTo(root.get("data"), filtro.ate()));
            }
            if (filtro.precoMax() != null) {
                // lessThanOrEqualTo já descarta preço nulo (não informado)
                condicoes.add(cb.lessThanOrEqualTo(root.get("preco"), filtro.precoMax()));
            }

            return cb.and(condicoes.toArray(Predicate[]::new));
        };
    }

    // Pares de letras para o translate(): cada acentuada vira a sem acento na mesma posição
    private static final String COM_ACENTO = "áàâãäéèêëíìîïóòôõöúùûüçñ";
    private static final String SEM_ACENTO = "aaaaaeeeeiiiiooooouuuucn";

    /**
     * lower + translate no banco, para "karaoke" achar "Karaokê". O translate é nativo do
     * Postgres; a extensão unaccent faria o mesmo, mas exigiria CREATE EXTENSION no banco.
     */
    private static Expression<String> semAcento(CriteriaBuilder cb, Expression<String> coluna) {
        return cb.function("translate", String.class, cb.lower(coluna),
                cb.literal(COM_ACENTO), cb.literal(SEM_ACENTO));
    }

    /** O mesmo que {@link #semAcento} faz no banco, aplicado ao texto digitado. */
    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    /** Sem isso, um "%" ou "_" digitado na busca viraria curinga do LIKE. */
    private static String escaparLike(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
