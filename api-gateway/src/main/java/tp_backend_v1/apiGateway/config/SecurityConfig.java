package tp_backend_v1.apiGateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.context.annotation.Profile;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
@Profile("!dev")
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/actuator/health", "/actuator/info").permitAll()
                        .pathMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // Ejemplo de restricción por rol para todos los endpoints expuestos vía gateway
                        .anyExchange().hasRole("USER")
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    /**
     * Convierte los roles de Keycloak (realm_access y resource_access) a authorities con prefijo ROLE_.
     */
    private Converter<Jwt, Mono<? extends AbstractAuthenticationToken>> jwtAuthenticationConverter() {
        return (Jwt jwt) -> {
            var authorities = extractKeycloakRoles(jwt).stream()
                    .map(r -> "ROLE_" + r)
                    .map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                    .<GrantedAuthority>map(a -> a)
                    .toList();
            return Mono.just(new JwtAuthenticationToken(jwt, authorities));
        };
    }

    @SuppressWarnings("unchecked")
    private Set<String> extractKeycloakRoles(Jwt jwt) {
        Set<String> roles = new HashSet<>();
        Object realmAccess = jwt.getClaim("realm_access");
        if (realmAccess instanceof Map<?,?> map) {
            Object rs = map.get("roles");
            if (rs instanceof Collection<?> coll) {
                coll.forEach(r -> roles.add(String.valueOf(r)));
            }
        }
        Object resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess instanceof Map<?,?> map) {
            for (Object clientEntryObj : map.entrySet()) {
                Map.Entry<?,?> clientEntry = (Map.Entry<?,?>) clientEntryObj;
                Object value = clientEntry.getValue();
                if (value instanceof Map<?,?> clientMap) {
                    Object cr = clientMap.get("roles");
                    if (cr instanceof Collection<?> coll) {
                        coll.forEach(r -> roles.add(String.valueOf(r)));
                    }
                }
            }
        }
        return roles;
    }
}