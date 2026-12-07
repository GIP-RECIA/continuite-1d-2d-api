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
package fr.recia.ent_continuite_1d_2d_api.client.impl;

import fr.recia.ent_continuite_1d_2d_api.client.PrimotExport;
import fr.recia.ent_continuite_1d_2d_api.exception.ExportIntrouvableException;
import fr.recia.ent_continuite_1d_2d_api.exception.PrimotAuthentificationException;
import fr.recia.ent_continuite_1d_2d_api.exception.PrimotIndisponibleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class PrimotTransferClientImplTest {

    private static final String BASE_URL = "https://www.primot.fr";
    private static final String INE = "180270942GG";

    private MockRestServiceServer mockServer;
    private PrimotTransferClientImpl client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        mockServer = MockRestServiceServer.bindTo(builder).build();

        client = new PrimotTransferClientImpl(builder.build());
    }

    @Test
    void openShouldReturnExportWithBodyWhenPrimotReturns200() throws IOException {
        mockServer.expect(requestTo(BASE_URL + "/workspace/transfer/" + INE))
                .andRespond(withSuccess("contenu-du-zip", MediaType.APPLICATION_OCTET_STREAM));

        try (PrimotExport export = client.open(INE)) {
            String content = StreamUtils.copyToString(export.getContent(), StandardCharsets.UTF_8);
            assertThat(content).isEqualTo("contenu-du-zip");
        }
    }

    @Test
    void openShouldThrowExportIntrouvableWhenPrimotReturns404() {
        mockServer.expect(requestTo(BASE_URL + "/workspace/transfer/" + INE))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.open(INE)).isInstanceOf(ExportIntrouvableException.class);
    }

    @Test
    void openShouldThrowPrimotAuthentificationWhenPrimotReturns302() {
        mockServer.expect(requestTo(BASE_URL + "/workspace/transfer/" + INE))
                .andRespond(withStatus(HttpStatus.FOUND));

        assertThatThrownBy(() -> client.open(INE)).isInstanceOf(PrimotAuthentificationException.class);
    }

    @Test
    void openShouldThrowPrimotIndisponibleWhenPrimotReturns500() {
        mockServer.expect(requestTo(BASE_URL + "/workspace/transfer/" + INE))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.open(INE)).isInstanceOf(PrimotIndisponibleException.class);
    }

    @Test
    void openShouldThrowPrimotIndisponibleWhenConnectionFails() {
        mockServer.expect(requestTo(BASE_URL + "/workspace/transfer/" + INE))
                .andRespond(request -> {
                    throw new IOException("connexion refusee");
                });

        assertThatThrownBy(() -> client.open(INE)).isInstanceOf(PrimotIndisponibleException.class);
    }
}
