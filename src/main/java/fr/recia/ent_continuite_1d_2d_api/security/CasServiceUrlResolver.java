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
import fr.recia.ent_continuite_1d_2d_api.exception.InvalidDomainException;
import jakarta.servlet.http.HttpServletRequest;

public final class CasServiceUrlResolver {

    private CasServiceUrlResolver() {
    }

    public static String resolve(HttpServletRequest request, CasProperties casProperties) {
        String host = resolveHost(request);

        if (!casProperties.getAuthorizedDomains().contains(host)) {
            throw new InvalidDomainException(host);
        }

        String scheme = firstForwardedValue(request.getHeader("X-Forwarded-Proto"));
        if (scheme == null) {
            scheme = request.getScheme();
        }

        return scheme + "://" + host + casProperties.getCasServiceId();
    }

    public static String resolveHost(HttpServletRequest request) {
        String host = firstForwardedValue(request.getHeader("X-Forwarded-Host"));
        return host != null ? host : request.getServerName();
    }

    private static String firstForwardedValue(String headerValue) {
        if (headerValue == null) {
            return null;
        }
        return headerValue.split(",")[0].trim();
    }
}
