package org.example.tarolando.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/** Serve os arquivos enviados (fotos das postagens) direto da pasta de uploads. */
@Configuration
public class UploadsConfig implements WebMvcConfigurer {

    @Value("${tarolando.uploads.dir:uploads}")
    private String diretorioUploads;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String local = Path.of(diretorioUploads).toAbsolutePath().normalize().toUri().toString();
        // Sem a barra final o Spring trata a pasta como arquivo e não acha nada dentro dela
        if (!local.endsWith("/")) {
            local += "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(local);
    }
}
