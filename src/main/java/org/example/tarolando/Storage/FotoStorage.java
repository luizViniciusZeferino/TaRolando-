package org.example.tarolando.Storage;

import lombok.extern.slf4j.Slf4j;
import org.example.tarolando.Config.ArquivoInvalidoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Guarda as fotos (postagens e estabelecimentos) num bucket público do Supabase Storage,
 * cada tipo numa pasta própria dentro do bucket. Assim a URL salva no banco funciona
 * em qualquer máquina, e não só na de quem subiu a foto.
 * O nome do arquivo é sempre gerado aqui e a extensão sai do tipo validado,
 * então nada do que o usuário manda vira caminho ou extensão no bucket.
 */
@Slf4j
@Service
public class FotoStorage {

    public static final String PASTA_POSTAGENS = "postagens";
    public static final String PASTA_ESTABELECIMENTOS = "estabelecimentos";

    private static final Map<String, String> EXTENSOES = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp"
    );

    // Só aceita apagar caminhos no formato que o salvar() gera: <pasta>/<uuid>.<extensão>
    private static final Pattern CAMINHO_GERADO =
            Pattern.compile("(postagens|estabelecimentos)/([0-9a-f-]{36}\\.(jpg|png|webp))");

    private final RestClient supabase;
    private final String bucket;
    private final String prefixoUrlPublica;

    public FotoStorage(@Value("${tarolando.supabase.url}") String urlSupabase,
                       @Value("${tarolando.supabase.service-key}") String chaveServico,
                       @Value("${tarolando.supabase.bucket:fotos}") String bucket) {
        String base = urlSupabase.endsWith("/") ? urlSupabase.substring(0, urlSupabase.length() - 1) : urlSupabase;
        this.bucket = bucket;
        this.prefixoUrlPublica = base + "/storage/v1/object/public/" + bucket + "/";
        this.supabase = RestClient.builder()
                .baseUrl(base + "/storage/v1")
                .defaultHeader("apikey", chaveServico)
                .defaultHeader("Authorization", "Bearer " + chaveServico)
                .build();
        garantirBucket();
    }

    /** Salva a imagem na pasta indicada ({@link #PASTA_POSTAGENS} ou {@link #PASTA_ESTABELECIMENTOS}) e devolve a URL pública dela. */
    public String salvar(MultipartFile arquivo, String pasta) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ArquivoInvalidoException("Envie um arquivo de imagem no campo 'foto'.");
        }
        String extensao = EXTENSOES.get(arquivo.getContentType());
        if (extensao == null || !assinaturaConfere(arquivo, extensao)) {
            throw new ArquivoInvalidoException("A foto precisa ser uma imagem JPG, PNG ou WEBP.");
        }

        String nome = UUID.randomUUID() + "." + extensao;
        try {
            supabase.post()
                    .uri("/object/{bucket}/{pasta}/{nome}", bucket, pasta, nome)
                    .contentType(MediaType.parseMediaType(arquivo.getContentType()))
                    .body(arquivo.getBytes())
                    .retrieve()
                    .toBodilessEntity();
        } catch (IOException | RestClientException e) {
            throw new IllegalStateException("Falha ao salvar a foto.", e);
        }
        return prefixoUrlPublica + pasta + "/" + nome;
    }

    /**
     * Copia, dentro do bucket, a foto de uma URL gerada por {@link #salvar} para um arquivo novo
     * na pasta indicada e devolve a URL pública da cópia. Nulo devolve nulo; URL de fora do bucket
     * é devolvida como está, já que {@link #apagar} nunca mexe nela.
     */
    public String copiar(String fotoUrl, String pasta) {
        if (fotoUrl == null || !fotoUrl.startsWith(prefixoUrlPublica)) {
            return fotoUrl;
        }
        Matcher caminho = CAMINHO_GERADO.matcher(fotoUrl.substring(prefixoUrlPublica.length()));
        if (!caminho.matches()) {
            return fotoUrl;
        }
        String destino = pasta + "/" + UUID.randomUUID() + "." + caminho.group(3);
        try {
            supabase.post()
                    .uri("/object/copy")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("bucketId", bucket, "sourceKey", caminho.group(), "destinationKey", destino))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new IllegalStateException("Falha ao copiar a foto.", e);
        }
        return prefixoUrlPublica + destino;
    }

    /** Apaga o arquivo de uma URL gerada por {@link #salvar}; ignora nulo ou URL de fora. */
    public void apagar(String fotoUrl) {
        if (fotoUrl == null || !fotoUrl.startsWith(prefixoUrlPublica)) {
            return;
        }
        Matcher caminho = CAMINHO_GERADO.matcher(fotoUrl.substring(prefixoUrlPublica.length()));
        if (!caminho.matches()) {
            return;
        }
        try {
            supabase.delete()
                    .uri("/object/{bucket}/{pasta}/{nome}", bucket, caminho.group(1), caminho.group(2))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            // Arquivo órfão no bucket não quebra nada para o usuário; não vale falhar a requisição
            log.warn("Não foi possível apagar a foto {} do Supabase Storage", caminho.group(), e);
        }
    }

    /** Cria o bucket público na primeira subida; se já existir, o Supabase responde 400/409 e segue o jogo. */
    private void garantirBucket() {
        try {
            supabase.post()
                    .uri("/bucket")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("id", bucket, "name", bucket, "public", true))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Bucket '{}' criado no Supabase Storage", bucket);
        } catch (RestClientResponseException e) {
            HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
            if (status != HttpStatus.BAD_REQUEST && status != HttpStatus.CONFLICT) {
                log.warn("Não foi possível conferir o bucket '{}' no Supabase Storage: {}", bucket, e.getMessage());
            }
        } catch (RestClientException e) {
            // Sem rede não impede a API de subir; o erro aparece de novo no primeiro upload
            log.warn("Não foi possível falar com o Supabase Storage: {}", e.getMessage());
        }
    }

    /** O Content-Type vem do navegador e pode mentir, então confere os primeiros bytes do arquivo. */
    private boolean assinaturaConfere(MultipartFile arquivo, String extensao) {
        byte[] b = new byte[12];
        int lidos;
        try (InputStream entrada = arquivo.getInputStream()) {
            lidos = entrada.readNBytes(b, 0, b.length);
        } catch (IOException e) {
            return false;
        }
        if (lidos < 12) {
            return false;
        }
        return switch (extensao) {
            case "jpg" -> (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
            case "png" -> (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
            case "webp" -> b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
            default -> false;
        };
    }
}
