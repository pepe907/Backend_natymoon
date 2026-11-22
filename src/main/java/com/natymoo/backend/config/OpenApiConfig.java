package com.natymoo.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_COOKIE_JWT = "cookieAuth";

    @Bean
    public OpenAPI natymooOpenAPI() {
        String descripcionApi = """
                Documentacion de la API REST de Natymoo (tienda de ropa de descanso). \
                Backend en Spring Boot + PostgreSQL con autenticacion JWT guardada en una cookie httpOnly.

                ### Como probar endpoints protegidos desde aqui
                1. Abre el grupo **Autenticacion** y usa `POST /api/auth/login` con 'Try it out' (o `/api/auth/register` si no tienes cuenta).
                2. Al responder 200, el navegador ya guardo la cookie del JWT automaticamente.
                3. A partir de ahi, cualquier otro endpoint que pruebes desde esta misma pagina ya viaja autenticado, sin que tengas que pegar ningun token a mano.

                ### Roles
                - Publico (sin login): ver productos, categorias, variantes, imagenes, resenas.
                - Autenticado (cualquier rol): carrito, checkout, direcciones propias, resenas propias, novedades propias, consultar cupones.
                - ADMIN o EMPLEADO: cambiar estado de pedidos, aprobar/rechazar pagos, gestionar stock, resolver novedades.
                - Solo ADMIN: roles, usuarios, cupones (crear/editar/borrar), crear/borrar productos y categorias.
                """;

        return new OpenAPI()
                .info(new Info()
                        .title("Natymoo API")
                        .description(descripcionApi)
                        .version("1.0.0")
                        .contact(new Contact().name("Natymoo")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_COOKIE_JWT))
                .components(new Components()
                        .addSecuritySchemes(ESQUEMA_COOKIE_JWT, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("natymoo_token")
                                .description("JWT guardado como cookie httpOnly tras iniciar sesion en /api/auth/login")));
    }
}