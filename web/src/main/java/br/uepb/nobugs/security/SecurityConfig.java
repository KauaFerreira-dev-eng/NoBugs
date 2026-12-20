package br.uepb.nobugs.security;

import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Decisão registrada: SESSÃO no servidor (cookie), e não token JWT.
 * Motivo: a tela é servida pela própria aplicação Spring Boot (aplicação única, mesmo servidor).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** Hash BCrypt: a senha nunca é guardada nem comparada em texto puro. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuracao) throws Exception {
        return configuracao.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
            // CSRF desligado por simplicidade: o cookie de sessão usa SameSite=Strict (ver application.properties).
            .csrf(csrf -> csrf.disable())
            // ===== CONSOLE DO H2 (1 de 2): para LIGAR tire o // da linha de baixo; para DESLIGAR ponha // =====
            .headers(h -> h.frameOptions(f -> f.sameOrigin()))
            .authorizeHttpRequests(auth -> auth
                // ===== CONSOLE DO H2 (2 de 2): para LIGAR tire o // da linha de baixo; para DESLIGAR ponha // =====
                //.requestMatchers("/h2-console/**").permitAll()
                // públicas: a tela, o login e o cadastro
                .requestMatchers("/", "/index.html", "/saude", "/auth/login", "/auth/cadastro").permitAll()
                // o painel é só a "casca" da tela: quem protege os números é o /estatisticas (exige login e papel)
                .requestMatchers("/painel.html").permitAll()
                // listas fixas (categorias e órgãos), usadas pelas telas antes e depois do login
                .requestMatchers(HttpMethod.GET, "/ocorrencias/categorias", "/ocorrencias/orgaos").permitAll()
                // lista de bairros: só órgão e admin (filtro e painel). O morador não escolhe bairro.
                .requestMatchers(HttpMethod.GET, "/bairros").hasAnyRole("ORGAO", "ADMIN")
                // cadastro, desativação e lista completa de bairros: só o administrador
                .requestMatchers("/bairros/**").hasRole("ADMIN")
                // autorização por papel: a lista completa, o histórico, a reatribuição e os gráficos são do órgão e do administrador
                .requestMatchers(HttpMethod.GET, "/ocorrencias").hasAnyRole("ORGAO", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/ocorrencias/*/historico").hasAnyRole("ORGAO", "ADMIN")
                // relatos repetidos e quem reportou: dado da equipe, o morador não vê os nomes de quem reportou
                .requestMatchers(HttpMethod.GET, "/ocorrencias/*/relatos").hasAnyRole("ORGAO", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/ocorrencias/*/orgao").hasAnyRole("ORGAO", "ADMIN")
                // mudança de status: só órgão e admin (o morador consulta o histórico em /historico-status, que só exige login)
                .requestMatchers(HttpMethod.PATCH, "/ocorrencias/*/status").hasAnyRole("ORGAO", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/ocorrencias/*/risco").hasAnyRole("ORGAO", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/ocorrencias/*/historico-risco").hasAnyRole("ORGAO", "ADMIN")
                .requestMatchers("/estatisticas").hasAnyRole("ORGAO", "ADMIN")
                // todo o resto exige estar logado
                .anyRequest().authenticated())
            .exceptionHandling(erros -> erros
                // sem login -> 401 e com login mas sem permissão -> 403, os dois no mesmo formato de erro
                .authenticationEntryPoint((request, response, ex) ->
                        escrever(response, 401, "NAO_AUTENTICADO", "Faça login para continuar."))
                .accessDeniedHandler((request, response, ex) ->
                        escrever(response, 403, "SEM_PERMISSAO", "Você não tem permissão para esta ação.")));
        return http.build();
    }

    private void escrever(jakarta.servlet.http.HttpServletResponse response, int status, String codigo, String mensagem)
            throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getOutputStream().write(
                ("{\"codigo\":\"" + codigo + "\",\"mensagem\":\"" + mensagem + "\",\"campos\":{}}")
                        .getBytes(StandardCharsets.UTF_8));
    }
}
