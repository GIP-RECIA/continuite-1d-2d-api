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

import com.unboundid.ldap.listener.InMemoryDirectoryServer;
import com.unboundid.ldap.listener.InMemoryDirectoryServerConfig;
import com.unboundid.ldap.listener.InMemoryListenerConfig;
import com.unboundid.ldap.sdk.Entry;
import fr.recia.ent_continuite_1d_2d_api.config.bean.LdapProperties;
import fr.recia.ent_continuite_1d_2d_api.exception.LdapIndisponibleException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LdapSixthGradeClientImplTest {

    private static final String BASE_DN = "dc=esco-centre,dc=fr";

    private InMemoryDirectoryServer directoryServer;
    private LdapSixthGradeClientImpl client;

    @BeforeEach
    void setUp() throws Exception {
        InMemoryDirectoryServerConfig config = new InMemoryDirectoryServerConfig(BASE_DN);
        // schema non applique : ENTEleve/ENTEleveFiliere sont des attributs ESCO custom, absents du schema LDAP standard
        config.setSchema(null);
        config.setListenerConfigs(InMemoryListenerConfig.createLDAPConfig("default", 0));
        directoryServer = new InMemoryDirectoryServer(config);
        directoryServer.startListening();

        directoryServer.add(new Entry("dn: " + BASE_DN, "objectClass: top", "objectClass: domain", "dc: esco-centre"));
        directoryServer.add(new Entry("dn: uid=uid-6e," + BASE_DN,
                "objectClass: top", "objectClass: ENTEleve", "uid: uid-6e",
                "ENTEleveFiliere: 6EME", "ENTEleveINE: 1234567890A"));
        directoryServer.add(new Entry("dn: uid=uid-3e," + BASE_DN,
                "objectClass: top", "objectClass: ENTEleve", "uid: uid-3e",
                "ENTEleveFiliere: 3EME", "ENTEleveINE: 0987654321B"));

        LdapContextSource contextSource = new LdapContextSource();
        contextSource.setUrl("ldap://localhost:" + directoryServer.getListenPort());
        contextSource.setBase(BASE_DN);
        contextSource.afterPropertiesSet();

        LdapProperties ldapProperties = new LdapProperties();
        ldapProperties.setSixthGradeValue("6EME");

        client = new LdapSixthGradeClientImpl(new LdapTemplate(contextSource), ldapProperties);
    }

    @AfterEach
    void tearDown() {
        directoryServer.shutDown(true);
    }

    @Test
    void resolveIneShouldReturnIneForSixthGradeStudent() {
        assertThat(client.resolveIne("uid-6e")).contains("1234567890A");
    }

    @Test
    void resolveIneShouldReturnEmptyForOtherGrade() {
        assertThat(client.resolveIne("uid-3e")).isEmpty();
    }

    @Test
    void resolveIneShouldReturnEmptyForUnknownUid() {
        assertThat(client.resolveIne("uid-inconnu")).isEmpty();
    }

    @Test
    void resolveIneShouldWrapLdapFailureInsteadOfLeakingItRaw() throws Exception {
        LdapContextSource wrongBaseContextSource = new LdapContextSource();
        wrongBaseContextSource.setUrl("ldap://localhost:" + directoryServer.getListenPort());
        wrongBaseContextSource.setBase("dc=base-inexistante,dc=fr");
        wrongBaseContextSource.afterPropertiesSet();

        LdapProperties ldapProperties = new LdapProperties();
        ldapProperties.setSixthGradeValue("6EME");

        LdapSixthGradeClientImpl clientWithWrongBase =
                new LdapSixthGradeClientImpl(new LdapTemplate(wrongBaseContextSource), ldapProperties);

        assertThatThrownBy(() -> clientWithWrongBase.resolveIne("uid-6e"))
                .isInstanceOf(LdapIndisponibleException.class);
    }
}
