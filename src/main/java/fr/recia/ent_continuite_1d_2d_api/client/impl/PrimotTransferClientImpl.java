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
import fr.recia.ent_continuite_1d_2d_api.client.PrimotTransferClient;
import fr.recia.ent_continuite_1d_2d_api.exception.ExportIntrouvableException;
import fr.recia.ent_continuite_1d_2d_api.exception.PrimotAuthentificationException;
import fr.recia.ent_continuite_1d_2d_api.exception.PrimotIndisponibleException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Service
@RequiredArgsConstructor
@Profile("!mock-primot")
public class PrimotTransferClientImpl implements PrimotTransferClient {

    private static final String TRANSFER_PATH = "/workspace/transfer/{ine}";

    private final RestClient primotRestClient;

    @Override
    public PrimotExport open(String ine) {
        ClientHttpResponse response;
        try {
            // close=false : on garde la connexion ouverte, le corps sera lu plus tard, en flux,
            // une fois que le controller a decide du code HTTP de sa propre reponse
            response = primotRestClient.get()
                    .uri(TRANSFER_PATH, ine)
                    .exchange((request, resp) -> resp, false);
        } catch (ResourceAccessException e) {
            throw new PrimotIndisponibleException("Impossible de joindre PrimOT pour l'INE " + ine, e);
        }

        HttpStatusCode status;
        try {
            status = response.getStatusCode();
        } catch (IOException e) {
            response.close();
            throw new PrimotIndisponibleException("Impossible de lire le statut de la reponse PrimOT pour l'INE " + ine, e);
        }

        if (status.is3xxRedirection()) {
            response.close();
            throw new PrimotAuthentificationException(
                    "PrimOT a renvoye " + status + " - identifiants d'appel a PrimOT invalides");
        }
        if (status.value() == HttpStatus.NOT_FOUND.value()) {
            response.close();
            throw new ExportIntrouvableException(ine);
        }
        if (status.isError()) {
            response.close();
            throw new PrimotIndisponibleException(
                    "Reponse inattendue de PrimOT (" + status + ") pour l'INE " + ine, null);
        }

        return new ClientHttpResponseExport(response);
    }

    private record ClientHttpResponseExport(ClientHttpResponse response) implements PrimotExport {

        @Override
        public InputStream getContent() {
            try {
                return response.getBody();
            } catch (IOException e) {
                throw new PrimotIndisponibleException("Impossible de lire le corps de la reponse PrimOT", e);
            }
        }

        @Override
        public void close() {
            response.close();
        }
    }
}
