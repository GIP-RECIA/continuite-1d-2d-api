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
package fr.recia.ent_continuite_1d_2d_api.web.rest;

import fr.recia.ent_continuite_1d_2d_api.client.PrimotExport;
import fr.recia.ent_continuite_1d_2d_api.client.PrimotTransferClient;
import fr.recia.ent_continuite_1d_2d_api.config.bean.AvailabilityProperties;
import fr.recia.ent_continuite_1d_2d_api.exception.ExportIntrouvableException;
import fr.recia.ent_continuite_1d_2d_api.security.CasStudentPrincipal;
import fr.recia.ent_continuite_1d_2d_api.web.rest.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {ExportController.class, HealthCheckController.class})
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ExportControllerTest {

    private static final String INE = "180270942GG";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PrimotTransferClient primotTransferClient;

    @MockitoBean
    private AvailabilityProperties availabilityProperties;

    /*
     * addFilters=false desactive toute la chaine de filtres Spring Security (y compris celui qui
     * ferait normalement vivre l'authentification le temps de la requete) - donc le post-processor
     * SecurityMockMvcRequestPostProcessors.authentication(...) n'a aucun effet ici. On peuple le
     * SecurityContextHolder directement : MockMvc s'execute sur le meme thread que le test.
     */
    @BeforeEach
    void setUpSecurityContext() {
        TestingAuthenticationToken authentication =
                new TestingAuthenticationToken(new CasStudentPrincipal("jdupont", INE), null, "ROLE_USER");
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(availabilityProperties.isCurrentlyAvailable()).thenReturn(true);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void exportShouldStreamZipWithCorrectHeadersWhenPrimotHasExport() throws Exception {
        InputStream content = new ByteArrayInputStream("contenu-du-zip".getBytes(StandardCharsets.UTF_8));
        when(primotTransferClient.open(eq(INE))).thenReturn(new PrimotExport() {
            @Override
            public InputStream getContent() {
                return content;
            }

            @Override
            public void close() {
                // rien a fermer
            }
        });

        MvcResult mvcResult = mockMvc.perform(get("/api/export"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + INE + ".zip\""))
                .andExpect(content().string("contenu-du-zip"));
    }

    @Test
    void exportShouldReturn404WhenExportNotFound() throws Exception {
        doThrow(new ExportIntrouvableException(INE)).when(primotTransferClient).open(eq(INE));

        mockMvc.perform(get("/api/export"))
                .andExpect(status().isNotFound());
    }

    @Test
    void exportShouldReturn403WhenServiceUnavailable() throws Exception {
        when(availabilityProperties.isCurrentlyAvailable()).thenReturn(false);

        mockMvc.perform(get("/api/export"))
                .andExpect(status().isForbidden());
    }

    @Test
    void healthCheckShouldReturn200() throws Exception {
        mockMvc.perform(get("/health-check"))
                .andExpect(status().isOk());
    }
}
