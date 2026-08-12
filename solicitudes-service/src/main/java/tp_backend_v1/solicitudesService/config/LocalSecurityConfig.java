package tp_backend_v1.solicitudesService.config; // Ajusta el paquete

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;
import java.util.List;

@Configuration
@EnableWebSecurity
@Profile("dev") // <--- Solo se activa en este perfil
public class LocalSecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Sin CSRF
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll()) // Todo permitido
                // Inyectamos el filtro mágico que te "loguea" automáticamente
                .addFilterBefore(new FakeUserFilter(), BasicAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Este filtro simula que siempre hay un usuario "Super Admin" conectado.
     * Así tus @PreAuthorize no fallan y puedes probar todo.
     */
    private static class FakeUserFilter implements Filter {
        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {

            // Creamos un usuario falso con TODOS los roles
            var auth = new UsernamePasswordAuthenticationToken(
                    "usuario_local",
                    null,
                    List.of(
                            new SimpleGrantedAuthority("ROLE_Operador"),
                            new SimpleGrantedAuthority("ROLE_Cliente"),
                            new SimpleGrantedAuthority("ROLE_Transportista")
                    )
            );

            // Lo metemos en el contexto de seguridad
            SecurityContextHolder.getContext().setAuthentication(auth);

            chain.doFilter(request, response);
        }
    }
}