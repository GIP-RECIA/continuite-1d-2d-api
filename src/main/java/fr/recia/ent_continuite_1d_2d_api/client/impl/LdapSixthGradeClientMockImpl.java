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

import fr.recia.ent_continuite_1d_2d_api.client.LdapSixthGradeClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Set;

@Slf4j
@Service
@Profile("mock")
public class LdapSixthGradeClientMockImpl implements LdapSixthGradeClient {

    // uid geres par le profil mock - alignes sur le seed docker-referentiel-test
    private static final Set<String> SIXTH_GRADE_UIDS = Set.of("F1700joj", "mock-6e");

    @Override
    public boolean isSixthGrade(String uid) {
        boolean sixthGrade = SIXTH_GRADE_UIDS.contains(uid);
        log.debug("[mock] isSixthGrade({}) = {}", uid, sixthGrade);
        return sixthGrade;
    }
}
