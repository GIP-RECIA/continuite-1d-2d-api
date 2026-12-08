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
package fr.recia.ent_continuite_1d_2d_api.config;

import fr.recia.ent_continuite_1d_2d_api.config.bean.ReferentielProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
@Profile("!mock")
@RequiredArgsConstructor
public class ReferentielDataSourceConfig {

    private final ReferentielProperties referentielProperties;

    @Bean
    public DataSource referentielDataSource() {
        return DataSourceBuilder.create()
                .url(referentielProperties.getUrl())
                .username(referentielProperties.getUsername())
                .password(referentielProperties.getPassword())
                .build();
    }

    @Bean
    public JdbcTemplate referentielJdbcTemplate(DataSource referentielDataSource) {
        return new JdbcTemplate(referentielDataSource);
    }
}
