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
import fr.recia.ent_continuite_1d_2d_api.repository.ReferenceDataRepository;
import fr.recia.ent_continuite_1d_2d_api.security.CasStudentPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Remplace SecurityConfig en developpement local (profil mock-no-cas) : pas de serveur CAS
 * disponible, on simule un uid deja authentifie et on le fait passer par la vraie chaine
 * LDAP -> BDD (impls mock), pour tester isSixthGrade/resolveIne sans vrai CAS.
 */
@Slf4j
@Configuration
@Profile("mock-no-cas")
public class MockSecurityConfig {

    @Value("${app.mock.uid:F1700joj}")
    private String mockUid;

    @Bean
    public SecurityFilterChain mockFilterChain(
            HttpSecurity http, LdapSixthGradeClient ldapSixthGradeClient, ReferenceDataRepository referenceDataRepository
    ) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .addFilterBefore(
                        new MockAuthenticationFilter(mockUid, ldapSixthGradeClient, referenceDataRepository),
                        UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll());
        return http.build();
    }

    @Slf4j
    @RequiredArgsConstructor
    private static final class MockAuthenticationFilter extends OncePerRequestFilter {

        private final String uid;
        private final LdapSixthGradeClient ldapSixthGradeClient;
        private final ReferenceDataRepository referenceDataRepository;

        @Override
        protected void doFilterInternal(
                HttpServletRequest request, HttpServletResponse response, FilterChain filterChain
        ) throws ServletException, IOException {
            if (!ldapSixthGradeClient.isSixthGrade(uid)) {
                log.warn("[mock] uid {} non scolarise en 6eme - 403", uid);
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "non scolarise en 6eme (mock)");
                return;
            }

            String ine = referenceDataRepository.resolveIne(uid)
                    .orElseThrow(() -> new IllegalStateException("[mock] INE introuvable pour uid " + uid));

            log.warn("[mock] uid simule : {} -> INE {}", uid, ine);
            SecurityContextHolder.getContext().setAuthentication(
                    new TestingAuthenticationToken(new CasStudentPrincipal(uid, ine), null, "ROLE_USER"));
            filterChain.doFilter(request, response);
        }
    }
}
