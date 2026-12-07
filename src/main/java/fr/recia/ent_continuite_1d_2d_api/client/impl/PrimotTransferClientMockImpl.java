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
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@Profile("mock")
public class PrimotTransferClientMockImpl implements PrimotTransferClient {

    private static final String INE_INTROUVABLE = "000000000XX";

    @Override
    public PrimotExport open(String ine) {
        if (INE_INTROUVABLE.equals(ine)) {
            throw new ExportIntrouvableException(ine);
        }

        log.debug("[mock] Fourniture d'un faux export pour l'INE {}", ine);
        String contenu = "Faux contenu de zip pour l'INE " + ine;
        InputStream content = new ByteArrayInputStream(contenu.getBytes(StandardCharsets.UTF_8));

        return new PrimotExport() {
            @Override
            public InputStream getContent() {
                return content;
            }

            @Override
            public void close() {
                // flux en memoire, rien a liberer
            }
        };
    }
}
