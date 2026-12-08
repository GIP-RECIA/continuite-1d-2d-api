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

import fr.recia.ent_continuite_1d_2d_api.config.bean.AvailabilityProperties;
import fr.recia.ent_continuite_1d_2d_api.config.bean.FrontProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class ConfigurationController {

    private static final DateTimeFormatter DEADLINE_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final FrontProperties frontProperties;
    private final AvailabilityProperties availabilityProperties;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> getConfiguration() {
        LocalDate endDate = availabilityProperties.getEndDate();

        return ResponseEntity.ok(Map.of(
                "front", frontProperties,
                "export", Map.of("deadlineDate", endDate == null ? "" : endDate.format(DEADLINE_DATE_FORMAT)),
                "available", availabilityProperties.isCurrentlyAvailable()));
    }
}
