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
import fr.recia.ent_continuite_1d_2d_api.exception.PrimotIndisponibleException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@Profile("mock-primot")
public class PrimotTransferClientMockImpl implements PrimotTransferClient {

    private static final String INE_INTROUVABLE = "000000000XX";

    @PostConstruct
    void init() {
        log.warn("========================================================");
        log.warn(" CLIENT PRIMOT MOCK ACTIF - AUCUN APPEL REEL VERS PRIMOT");
        log.warn(" Les zips fournis sont des faux, generes localement");
        log.warn("========================================================");
    }

    @Override
    public PrimotExport open(String ine) {
        if (INE_INTROUVABLE.equals(ine)) {
            throw new ExportIntrouvableException(ine);
        }

        log.debug("[mock] Fourniture d'un faux export pour l'INE {}", ine);
        InputStream content = new ByteArrayInputStream(buildFakeZip(ine));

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

    /**
     * Reproduit la structure reelle d'un export PrimOT (INE.zip > PrimOT > Mes documents / Documents partages)
     * avec quelques faux fichiers, pour pouvoir tester un vrai telechargement de zip en local.
     */
    private static byte[] buildFakeZip(String ine) {
        try (ByteArrayOutputStream buffer = new ByteArrayOutputStream();
             ZipOutputStream zip = new ZipOutputStream(buffer)) {

            addEntry(zip, "PrimOT/Mes documents/exemple-personnel.txt",
                    "Faux document personnel pour l'INE " + ine);
            addEntry(zip, "PrimOT/Documents partages/exemple-partage.txt",
                    "Faux document partage pour l'INE " + ine);

            zip.finish();
            return buffer.toByteArray();
        } catch (IOException e) {
            throw new PrimotIndisponibleException("[mock] Impossible de construire le faux zip", e);
        }
    }

    private static void addEntry(ZipOutputStream zip, String name, String content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }
}
