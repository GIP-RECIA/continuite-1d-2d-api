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
import fr.recia.ent_continuite_1d_2d_api.exception.ServiceIndisponibleException;
import fr.recia.ent_continuite_1d_2d_api.security.CasStudentPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExportController {

    private final PrimotTransferClient primotTransferClient;
    private final AvailabilityProperties availabilityProperties;

    @GetMapping("/export")
    public ResponseEntity<StreamingResponseBody> export(@AuthenticationPrincipal CasStudentPrincipal principal) {
        if (!availabilityProperties.isCurrentlyAvailable()) {
            throw new ServiceIndisponibleException("Ce service n'est plus disponible.");
        }

        String ine = principal.getIne();

        // ouvert ici, de maniere synchrone : si PrimOT repond 404/302/500, l'exception remonte
        // au GlobalExceptionHandler AVANT que cette reponse 200 ne soit engagee vers le navigateur
        PrimotExport export = primotTransferClient.open(ine);

        StreamingResponseBody body = destination -> {
            try (export) {
                StreamUtils.copy(export.getContent(), destination);
            }
        };

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + ine + ".zip\"")
                .body(body);
    }
}
