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
package fr.recia.ent_continuite_1d_2d_api.web.rest.exception;

import fr.recia.ent_continuite_1d_2d_api.exception.ExportIntrouvableException;
import fr.recia.ent_continuite_1d_2d_api.exception.PrimotAuthentificationException;
import fr.recia.ent_continuite_1d_2d_api.exception.PrimotIndisponibleException;
import fr.recia.ent_continuite_1d_2d_api.exception.ServiceIndisponibleException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ExportIntrouvableException.class)
    public ResponseEntity<Map<String, String>> handleExportIntrouvable(ExportIntrouvableException e) {
        // cas attendu/majoritaire (propose a tous les 6e, pas seulement aux anciens utilisateurs de PrimOT) : pas un WARN
        log.info(e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "EXPORT_NOT_FOUND", "message", e.getMessage()));
    }

    @ExceptionHandler(PrimotAuthentificationException.class)
    public ResponseEntity<Map<String, String>> handlePrimotAuthentification(PrimotAuthentificationException e) {
        log.error(e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("error", "PRIMOT_CONFIG_ERROR", "message", "Erreur de configuration interne"));
    }

    @ExceptionHandler(PrimotIndisponibleException.class)
    public ResponseEntity<Map<String, String>> handlePrimotIndisponible(PrimotIndisponibleException e) {
        log.error(e.getMessage(), e.getCause());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "PRIMOT_UNAVAILABLE", "message", "Service PrimOT indisponible"));
    }

    @ExceptionHandler(ServiceIndisponibleException.class)
    public ResponseEntity<Map<String, String>> handleServiceIndisponible(ServiceIndisponibleException e) {
        log.info(e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "SERVICE_UNAVAILABLE", "message", e.getMessage()));
    }
}
