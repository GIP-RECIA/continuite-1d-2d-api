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
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

@Slf4j
public class AuthorizedDomainFilter extends OncePerRequestFilter {

    private static final Set<String> CAS_PROTECTED_PATHS = Set.of("/api/export", "/", "/index.html");

    private final CasProperties casProperties;

    public AuthorizedDomainFilter(CasProperties casProperties) {
        this.casProperties = casProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getServletPath();
        boolean needsDomainCheck = CAS_PROTECTED_PATHS.contains(path) || path.equals(casProperties.getCasTicketCallback());
        if (!needsDomainCheck) {
            filterChain.doFilter(request, response);
            return;
        }

        String host = CasServiceUrlResolver.resolveHost(request);
        if (!casProperties.getAuthorizedDomains().contains(host)) {
            log.warn("Invalid domain: {}", host);
            response.sendRedirect(request.getContextPath() + "/rejected?error=technical");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
