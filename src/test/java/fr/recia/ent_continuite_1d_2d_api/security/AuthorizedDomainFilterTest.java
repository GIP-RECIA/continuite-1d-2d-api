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
package fr.recia.ent_continuite_1d_2d_api.security;

import fr.recia.ent_continuite_1d_2d_api.config.bean.CasProperties;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class AuthorizedDomainFilterTest {

    private AuthorizedDomainFilter filter() {
        CasProperties casProperties = new CasProperties();
        casProperties.setAuthorizedDomains(List.of("college.example.local"));
        casProperties.setCasTicketCallback("/login/cas");
        return new AuthorizedDomainFilter(casProperties);
    }

    @Test
    void shouldLetAuthorizedDomainThroughOnExportPath() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/export");
        request.addHeader("X-Forwarded-Host", "college.example.local");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter().doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertThat(response.getRedirectedUrl()).isNull();
    }

    @Test
    void shouldLetAuthorizedDomainThroughOnIndexHtml() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/index.html");
        request.addHeader("X-Forwarded-Host", "college.example.local");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter().doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertThat(response.getRedirectedUrl()).isNull();
    }

    @Test
    void shouldRedirectAndStopChainForUnauthorizedDomainOnExportPath() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/export");
        request.setContextPath("/app");
        request.addHeader("X-Forwarded-Host", "attacker.example.local");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter().doFilter(request, response, chain);

        verify(chain, never()).doFilter(request, response);
        assertThat(response.getRedirectedUrl()).isEqualTo("/app/rejected?error=technical");
    }

    @Test
    void shouldRedirectAndStopChainForUnauthorizedDomainOnRootPath() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/index.html");
        request.setContextPath("/app");
        request.addHeader("X-Forwarded-Host", "attacker.example.local");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter().doFilter(request, response, chain);

        verify(chain, never()).doFilter(request, response);
        assertThat(response.getRedirectedUrl()).isEqualTo("/app/rejected?error=technical");
    }

    @Test
    void shouldCheckDomainOnCasTicketCallbackToo() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/login/cas");
        request.addHeader("X-Forwarded-Host", "attacker.example.local");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter().doFilter(request, response, chain);

        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void shouldLetUnrelatedPathsThroughRegardlessOfDomain() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/rejected");
        request.addHeader("X-Forwarded-Host", "attacker.example.local");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter().doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertThat(response.getRedirectedUrl()).isNull();
    }
}
