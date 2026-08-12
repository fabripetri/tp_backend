package tp_backend_v1.apiGateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.server.WebFilter;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
@Profile("dev") // Solo se activa con este perfil
public class LocalSecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeExchange(exchanges -> exchanges
                        .anyExchange().permitAll() // Deja pasar todo
                )
                // Inyectamos el filtro reactivo que simula el usuario
                .addFilterAt(fakeUserWebFilter(), SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

    /**
     * Filtro Reactivo (WebFilter) que inyecta un contexto de seguridad falso
     * en el flujo reactivo.
     */
    private WebFilter fakeUserWebFilter() {
        return (exchange, chain) -> {
            // 1. Creamos la autenticación falsa con todos los roles
            var auth = new UsernamePasswordAuthenticationToken(
                    "usuario_local_gateway",
                    null,
                    List.of(
                            new SimpleGrantedAuthority("ROLE_USER"),
                            new SimpleGrantedAuthority("ROLE_ADMIN"),
                            new SimpleGrantedAuthority("ROLE_Transportista"),
                            new SimpleGrantedAuthority("ROLE_Cliente")
                    )
            );

            // 2. Continuamos la cadena inyectando el contexto
            return chain.filter(exchange)
                    .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));
        };
    }
}