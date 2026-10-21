package org.example.tarolando.Dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Filtros da busca de postagens; todos opcionais e combinados com "e".
 *
 * @param texto            procura no título e na descrição, sem diferenciar maiúsculas
 * @param estabelecimentoId só as postagens deste estabelecimento
 * @param tipo             tipo exato (evento, promoção...), sem diferenciar maiúsculas
 * @param de               data mínima; sem nenhuma data, a busca parte de hoje
 * @param ate              data máxima
 * @param precoMax         preço máximo; 0 traz só as gratuitas e exclui as sem preço informado
 */
public record PostagemFiltro(
        String texto,
        UUID estabelecimentoId,
        String tipo,
        LocalDate de,
        LocalDate ate,
        BigDecimal precoMax
) {}
