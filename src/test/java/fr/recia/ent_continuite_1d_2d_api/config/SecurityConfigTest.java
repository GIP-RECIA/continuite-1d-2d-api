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

import fr.recia.ent_continuite_1d_2d_api.exception.AccessRefusedException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import static org.assertj.core.api.Assertions.assertThat;

// Seul le vrai CAS exerce l'AuthenticationFailureHandler - teste ici sans serveur CAS
class SecurityConfigTest {

    private final AuthenticationFailureHandler handler = new SecurityConfig(null).authenticationFailureHandler();

    @Test
    void shouldRedirectWithNotEligibleWhenAccessRefused() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContextPath("/app");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationFailure(request, response, new AccessRefusedException("uid"));

        assertThat(response.getRedirectedUrl()).isEqualTo("/app/rejected?error=not-eligible");
    }

    @Test
    void shouldRedirectWithTechnicalForOtherAuthenticationFailures() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContextPath("/app");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationFailure(request, response, new BadCredentialsException("INE introuvable"));

        assertThat(response.getRedirectedUrl()).isEqualTo("/app/rejected?error=technical");
    }
}
