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
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Slf4j
@Repository
@Profile("mock")
public class ReferenceDataRepositoryMockImpl implements ReferenceDataRepository {

    private static final Map<String, String> INE_BY_UID = Map.of(
            "F1700joj", "1234567890A",
            "mock-6e", "0000000001A"
    );

    @Override
    public Optional<String> resolveIne(String uid) {
        Optional<String> ine = Optional.ofNullable(INE_BY_UID.get(uid));
        log.debug("[mock] resolveIne({}) = {}", uid, ine);
        return ine;
    }
}
