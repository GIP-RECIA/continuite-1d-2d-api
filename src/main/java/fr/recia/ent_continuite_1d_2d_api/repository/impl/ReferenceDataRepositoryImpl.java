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
package fr.recia.ent_continuite_1d_2d_api.repository.impl;

import fr.recia.ent_continuite_1d_2d_api.repository.ReferenceDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Profile("!mock")
public class ReferenceDataRepositoryImpl implements ReferenceDataRepository {

    private static final String QUERY =
            "SELECT e.INE FROM apersonne a JOIN eleve e ON e.id = a.id WHERE a.uid = ?";

    private final JdbcTemplate referentielJdbcTemplate;

    @Override
    public Optional<String> resolveIne(String uid) {
        try {
            return Optional.ofNullable(referentielJdbcTemplate.queryForObject(QUERY, String.class, uid));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
}
