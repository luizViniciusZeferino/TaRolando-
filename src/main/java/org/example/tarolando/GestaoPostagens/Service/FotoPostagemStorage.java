package org.example.tarolando.GestaoPostagens.Service;

import org.example.tarolando.Config.ArquivoInvalidoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * Guarda as fotos das postagens numa pasta local, servida em /uploads/postagens/**.
 * O nome do arquivo é sempre gerado aqui e a extensão sai do tipo validado,
 * então nada do que o usuário manda vira caminho ou extensão no disco.
 */
@Service
public class FotoPostagemStorage {

    public static final String PREFIXO_URL = "/uploads/postagens/";

    private static final Map<String, String> EXTENSOES = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp"
    );

    private final Path pasta;

    public FotoPostagemStorage(@Value("${tarolando.uploads.dir:uploads}") String diretorioUploads) {
        this.pasta = Path.of(diretorioUploads, "postagens").toAbsolutePath().normalize();
        try {
            Files.createDirectories(pasta);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível criar a pasta de uploads: " + pasta, e);
        }
    }

    /** Salva a imagem e devolve a URL pública dela. */
    public String salvar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ArquivoInvalidoException("Envie um arquivo de imagem no campo 'foto'.");
        }
        String extensao = EXTENSOES.get(arquivo.getContentType());
        if (extensao == null || !assinaturaConfere(arquivo, extensao)) {
            throw new ArquivoInvalidoException("A foto precisa ser uma imagem JPG, PNG ou WEBP.");
        }

        String nome = UUID.randomUUID() + "." + extensao;
        try (InputStream entrada = arquivo.getInputStream()) {
            Files.copy(entrada, pasta.resolve(nome), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao salvar a foto.", e);
        }
        return PREFIXO_URL + nome;
    }

    /** Apaga o arquivo de uma URL gerada por {@link #salvar}; ignora nulo ou URL de fora. */
    public void apagar(String fotoUrl) {
        if (fotoUrl == null || !fotoUrl.startsWith(PREFIXO_URL)) {
            return;
        }
        Path arquivo = pasta.resolve(fotoUrl.substring(PREFIXO_URL.length())).normalize();
        if (!arquivo.startsWith(pasta)) {
            return;
        }
        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException e) {
            // Arquivo órfão no disco não quebra nada para o usuário; não vale falhar a requisição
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
