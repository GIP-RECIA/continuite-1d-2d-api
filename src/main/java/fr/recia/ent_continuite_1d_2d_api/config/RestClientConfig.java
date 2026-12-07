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

import fr.recia.ent_continuite_1d_2d_api.config.bean.PrimotProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration
@RequiredArgsConstructor
public class RestClientConfig {

    private final PrimotProperties primotProperties;

    /**
     * Redirect.NEVER : PrimOT renvoie un 302 (pas un 401) quand les identifiants d'appel sont invalides,
     * il ne faut surtout pas suivre cette redirection silencieusement.
     */
    @Bean
    public RestClient primotRestClient() {
        HttpClient httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        return RestClient.builder()
                .baseUrl(primotProperties.getBaseUrl())
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .requestInterceptor(new BasicAuthenticationInterceptor(
                        primotProperties.getUsername(), primotProperties.getPassword()))
                .build();
    }
}
