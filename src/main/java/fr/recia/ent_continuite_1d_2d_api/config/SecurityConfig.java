/*
 * Copyright © 2026 GIP-RECIA (https://www.recia.fr/)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package fr.recia.ent_continuite_1d_2d_api.config;

import fr.recia.ent_continuite_1d_2d_api.client.LdapSixthGradeClient;
import fr.recia.ent_continuite_1d_2d_api.config.bean.CasProperties;
import fr.recia.ent_continuite_1d_2d_api.exception.AccessRefusedException;
import fr.recia.ent_continuite_1d_2d_api.security.AuthorizedDomainFilter;
import fr.recia.ent_continuite_1d_2d_api.security.CasStudentPrincipal;
import fr.recia.ent_continuite_1d_2d_api.security.CustomCasAuthenticationEntryPoint;
import fr.recia.ent_continuite_1d_2d_api.security.DomainAwareServiceAuthenticationDetailsSource;
import lombok.RequiredArgsConstructor;
import org.apereo.cas.client.validation.Assertion;
import org.apereo.cas.client.validation.Cas20ServiceTicketValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.cas.ServiceProperties;
import org.springframework.security.cas.authentication.CasAssertionAuthenticationToken;
import org.springframework.security.cas.authentication.CasAuthenticationProvider;
import org.springframework.security.cas.web.CasAuthenticationEntryPoint;
import org.springframework.security.cas.web.CasAuthenticationFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.AuthenticationUserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@Profile("!mock-no-cas")
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String PROVIDER_KEY = "continuite-1d-2d-api";

    private final CasProperties casProperties;

    @Bean
    public ServiceProperties serviceProperties() {
        ServiceProperties serviceProperties = new ServiceProperties();
        serviceProperties.setService(casProperties.getCasServiceId());
        serviceProperties.setSendRenew(false);
        return serviceProperties;
    }

    @Bean
    public Cas20ServiceTicketValidator cas20ServiceTicketValidator() {
        return new Cas20ServiceTicketValidator(casProperties.getCasServerUrl());
    }

    @Bean
    public AuthenticationUserDetailsService<CasAssertionAuthenticationToken> casUserDetailsService(
            LdapSixthGradeClient ldapSixthGradeClient
    ) {
        return token -> {
            Assertion assertion = token.getAssertion();
            String uid = assertion.getPrincipal().getName();

            String ine = ldapSixthGradeClient.resolveIne(uid)
                    .orElseThrow(() -> new AccessRefusedException(uid));

            return new CasStudentPrincipal(uid, ine);
        };
    }

    @Bean
    public CasAuthenticationProvider casAuthenticationProvider(
            Cas20ServiceTicketValidator ticketValidator,
            ServiceProperties serviceProperties,
            AuthenticationUserDetailsService<CasAssertionAuthenticationToken> casUserDetailsService
    ) {
        CasAuthenticationProvider provider = new CasAuthenticationProvider();
        provider.setServiceProperties(serviceProperties);
        provider.setTicketValidator(ticketValidator);
        provider.setAuthenticationUserDetailsService(casUserDetailsService);
        provider.setKey(PROVIDER_KEY);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(CasAuthenticationProvider casAuthenticationProvider) {
        return new ProviderManager(casAuthenticationProvider);
    }

    // Redirige vers le front avec un code exploitable plutot que le 401 brut de Spring Security
    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> {
            String reason = exception instanceof AccessRefusedException ? "not-eligible" : "technical";
            response.sendRedirect(request.getContextPath() + "/rejected?error=" + reason);
        };
    }

    @Bean
    public CasAuthenticationFilter casAuthenticationFilter(
            AuthenticationManager authenticationManager, AuthenticationFailureHandler authenticationFailureHandler
    ) {
        CasAuthenticationFilter filter = new CasAuthenticationFilter();
        filter.setAuthenticationManager(authenticationManager);
        filter.setFilterProcessesUrl(casProperties.getCasTicketCallback());
        filter.setAuthenticationFailureHandler(authenticationFailureHandler);
        filter.setAuthenticationDetailsSource(new DomainAwareServiceAuthenticationDetailsSource(casProperties));
        return filter;
    }

    @Bean
    public CasAuthenticationEntryPoint casAuthenticationEntryPoint(ServiceProperties serviceProperties) {
        CasAuthenticationEntryPoint entryPoint = new CustomCasAuthenticationEntryPoint(casProperties);
        entryPoint.setLoginUrl(casProperties.getCasServerLoginUrl());
        entryPoint.setServiceProperties(serviceProperties);
        return entryPoint;
    }

    @Bean
    public AuthorizedDomainFilter authorizedDomainFilter() {
        return new AuthorizedDomainFilter(casProperties);
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            AuthorizedDomainFilter authorizedDomainFilter,
            CasAuthenticationFilter casAuthenticationFilter,
            CasAuthenticationEntryPoint casAuthenticationEntryPoint,
            CasAuthenticationProvider casAuthenticationProvider
    ) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authenticationProvider(casAuthenticationProvider)
                .addFilterBefore(authorizedDomainFilter, CasAuthenticationFilter.class)
                .addFilterBefore(casAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(e -> e.authenticationEntryPoint(casAuthenticationEntryPoint))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/health-check").permitAll()
                        .requestMatchers("/api/config").permitAll()
                        .requestMatchers("/ui/**").permitAll()
                        .requestMatchers("/rejected").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(casProperties.getCasTicketCallback()).permitAll()
                        .requestMatchers("/", "/index.html", "/api/export").authenticated()
                        .anyRequest().denyAll());

        return http.build();
    }
}
