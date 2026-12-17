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
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CasServiceUrlResolverTest {

    private CasProperties casProperties() {
        CasProperties casProperties = new CasProperties();
        casProperties.setCasServiceId("/continuite-api/login/cas");
        casProperties.setAuthorizedDomains(List.of("college.example.local", "lycee.example.local"));
        return casProperties;
    }

    @Test
    void shouldBuildServiceUrlFromForwardedHostAndProto() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-Host", "college.example.local");
        request.addHeader("X-Forwarded-Proto", "https");

        String serviceUrl = CasServiceUrlResolver.resolve(request, casProperties());

        assertThat(serviceUrl).isEqualTo("https://college.example.local/continuite-api/login/cas");
    }

    @Test
    void shouldFallBackToServerNameAndSchemeWithoutForwardedHeaders() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServerName("lycee.example.local");
        request.setScheme("https");

        String serviceUrl = CasServiceUrlResolver.resolve(request, casProperties());

        assertThat(serviceUrl).isEqualTo("https://lycee.example.local/continuite-api/login/cas");
    }

    @Test
    void shouldRejectDomainNotInAllowList() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-Host", "attacker.example.local");

        assertThatThrownBy(() -> CasServiceUrlResolver.resolve(request, casProperties()))
                .isInstanceOf(InvalidDomainException.class);
    }

    @Test
    void shouldTakeFirstHostWhenHeaderListsSeveralForwardedHops() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-Host", "college.example.local, proxy.example.local");

        String serviceUrl = CasServiceUrlResolver.resolve(request, casProperties());

        assertThat(serviceUrl).startsWith("http://college.example.local");
    }
}
