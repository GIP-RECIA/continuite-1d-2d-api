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
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.cas.web.CasAuthenticationEntryPoint;

@Slf4j
public class CustomCasAuthenticationEntryPoint extends CasAuthenticationEntryPoint {

    private final CasProperties casProperties;

    public CustomCasAuthenticationEntryPoint(CasProperties casProperties) {
        this.casProperties = casProperties;
    }

    @Override
    protected String createServiceUrl(HttpServletRequest request, HttpServletResponse response) {
        return CasServiceUrlResolver.resolve(request, casProperties);
    }
}
