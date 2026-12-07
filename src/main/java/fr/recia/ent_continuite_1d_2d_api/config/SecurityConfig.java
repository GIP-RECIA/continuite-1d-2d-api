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

import fr.recia.ent_continuite_1d_2d_api.config.bean.CasProperties;
import fr.recia.ent_continuite_1d_2d_api.security.CasStudentPrincipal;
import lombok.RequiredArgsConstructor;
import org.apereo.cas.client.validation.Assertion;
import org.apereo.cas.client.validation.Cas20ServiceTicketValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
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

    /**
     * Extrait l'INE depuis les attributs CAS. Le nom de l'attribut (app.cas.ine-attribute-name)
     * doit etre confirme avec l'equipe CAS/ENT avant la mise en prod - en cas d'absence,
     * on echoue explicitement plutot que de laisser passer un INE nul/incorrect.
     */
    @Bean
    public AuthenticationUserDetailsService<CasAssertionAuthenticationToken> casUserDetailsService() {
        return token -> {
            Assertion assertion = token.getAssertion();
            String username = assertion.getPrincipal().getName();
            Object ine = assertion.getPrincipal().getAttributes().get(casProperties.getIneAttributeName());

            if (ine == null) {
                throw new BadCredentialsException(
                        "Attribut CAS '" + casProperties.getIneAttributeName() + "' absent pour l'utilisateur " + username);
            }

            return new CasStudentPrincipal(username, ine.toString());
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

    @Bean
    public CasAuthenticationFilter casAuthenticationFilter(AuthenticationManager authenticationManager) {
        CasAuthenticationFilter filter = new CasAuthenticationFilter();
        filter.setAuthenticationManager(authenticationManager);
        filter.setFilterProcessesUrl(casProperties.getCasTicketCallback());
        return filter;
    }

    @Bean
    public CasAuthenticationEntryPoint casAuthenticationEntryPoint(ServiceProperties serviceProperties) {
        CasAuthenticationEntryPoint entryPoint = new CasAuthenticationEntryPoint();
        entryPoint.setLoginUrl(casProperties.getCasServerLoginUrl());
        entryPoint.setServiceProperties(serviceProperties);
        return entryPoint;
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            CasAuthenticationFilter casAuthenticationFilter,
            CasAuthenticationEntryPoint casAuthenticationEntryPoint,
            CasAuthenticationProvider casAuthenticationProvider
    ) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authenticationProvider(casAuthenticationProvider)
                .addFilterBefore(casAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(e -> e.authenticationEntryPoint(casAuthenticationEntryPoint))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/health-check").permitAll()
                        .requestMatchers("/api/config").permitAll()
                        .requestMatchers(casProperties.getCasTicketCallback()).permitAll()
                        .anyRequest().authenticated());

        return http.build();
    }
}
