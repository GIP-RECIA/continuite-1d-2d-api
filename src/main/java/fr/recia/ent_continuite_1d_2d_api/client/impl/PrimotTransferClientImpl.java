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

import fr.recia.ent_continuite_1d_2d_api.client.PrimotTransferClient;
import fr.recia.ent_continuite_1d_2d_api.exception.ExportIntrouvableException;
import fr.recia.ent_continuite_1d_2d_api.exception.PrimotAuthentificationException;
import fr.recia.ent_continuite_1d_2d_api.exception.PrimotIndisponibleException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.OutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
@Profile("!mock")
public class PrimotTransferClientImpl implements PrimotTransferClient {

    private static final String TRANSFER_PATH = "/workspace/transfer/{ine}";

    private final RestClient primotRestClient;

    @Override
    public void transferTo(String ine, OutputStream destination) {
        try {
            primotRestClient.get()
                    .uri(TRANSFER_PATH, ine)
                    .exchange((request, response) -> {
                        if (response.getStatusCode().is3xxRedirection()) {
                            throw new PrimotAuthentificationException(
                                    "PrimOT a renvoye " + response.getStatusCode()
                                            + " - identifiants d'appel a PrimOT invalides");
                        }
                        if (response.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                            throw new ExportIntrouvableException(ine);
                        }
                        if (response.getStatusCode().isError()) {
                            throw new PrimotIndisponibleException(
                                    "Reponse inattendue de PrimOT (" + response.getStatusCode()
                                            + ") pour l'INE " + ine, null);
                        }
                        StreamUtils.copy(response.getBody(), destination);
                        return null;
                    });
        } catch (ResourceAccessException e) {
            throw new PrimotIndisponibleException("Impossible de joindre PrimOT pour l'INE " + ine, e);
        }
    }
}
