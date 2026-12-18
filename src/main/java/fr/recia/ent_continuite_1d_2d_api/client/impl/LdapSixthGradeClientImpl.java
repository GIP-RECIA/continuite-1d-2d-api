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
import fr.recia.ent_continuite_1d_2d_api.config.bean.LdapProperties;
import fr.recia.ent_continuite_1d_2d_api.exception.LdapIndisponibleException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Profile;
import org.springframework.ldap.NamingException;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.stereotype.Service;

import javax.naming.directory.Attribute;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Profile("!mock")
public class LdapSixthGradeClientImpl implements LdapSixthGradeClient {

    private static final String OBJECT_CLASS = "ENTEleve";
    private static final String FILIERE_ATTRIBUTE = "ENTEleveFiliere";
    private static final String INE_ATTRIBUTE = "ENTEleveINE";

    private final LdapTemplate ldapTemplate;
    private final LdapProperties ldapProperties;

    @Override
    @Cacheable("sixthGrade")
    public Optional<String> resolveIne(String uid) {
        var query = LdapQueryBuilder.query()
                .attributes(INE_ATTRIBUTE)
                .where("objectClass").is(OBJECT_CLASS)
                .and("uid").is(uid)
                .and(FILIERE_ATTRIBUTE).is(ldapProperties.getSixthGradeValue());

        List<String> results;
        try {
            results = ldapTemplate.search(query, (AttributesMapper<String>) attrs -> {
                Attribute ine = attrs.get(INE_ATTRIBUTE);
                return ine != null ? (String) ine.get() : null;
            });
        } catch (NamingException e) {
            throw new LdapIndisponibleException(uid, e);
        }

        return results.isEmpty() ? Optional.empty() : Optional.ofNullable(results.get(0));
    }
}
