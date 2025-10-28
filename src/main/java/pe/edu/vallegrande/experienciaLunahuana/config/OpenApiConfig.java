package pe.edu.vallegrande.experienciaLunahuana.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración de Swagger OpenAPI 3 para la documentación del proyecto Experiencia Lunahuaná.
 * 
 * Expone la documentación en:
 *   ➤ http://localhost:8085/swagger-ui.html
 *   ➤ http://localhost:8085/api-docs
 *
 * Además, habilita CORS para permitir el acceso desde cualquier origen.
 */
@Configuration
public class OpenApiConfig implements WebMvcConfigurer {

    /**
     * Configura un grupo de endpoints públicos para la documentación Swagger.
     * Se aplica a todas las rutas bajo /v1/api/**
     */
   @Bean
public GroupedOpenApi publicApi() {
    return GroupedOpenApi.builder()
            .group("springboot-public")
            .pathsToMatch("/api/**")  // ✅ ahora detectará /api/actividades, /api/clientes, etc.
            .build();
}


    /**
     * Configura la información general del API para Swagger UI.
     * Inyecta la URL base desde application.yml -> app.base-url
     */
    @Bean
    public OpenAPI apiInfo(@Value("${app.base-url}") String serverUrl) {
        return new OpenAPI()
                .addServersItem(new Server().url(serverUrl)) // Usa la URL base definida en el YAML
                .info(new Info()
                        .title("REST API - Experiencia Lunahuaná")
                        .description("API REST desarrollada con Spring Boot y SQL Server.")
                        .license(new License()
                                .name("Valle Grande")
                                .url("https://vallegrande.edu.pe"))
                        .version("1.0.0")
                );
    }

    /**
     * Configura CORS para permitir solicitudes desde cualquier origen y método HTTP.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*") // Permitir cualquier dominio (puedes restringirlo si lo necesitas)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
