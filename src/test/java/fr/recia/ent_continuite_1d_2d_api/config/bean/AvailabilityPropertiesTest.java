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
package fr.recia.ent_continuite_1d_2d_api.config.bean;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class AvailabilityPropertiesTest {

    @Test
    void shouldBeAvailableWhenEnabledAndNoWindowSet() {
        AvailabilityProperties properties = new AvailabilityProperties();
        properties.setEnabled(true);

        assertThat(properties.isCurrentlyAvailable()).isTrue();
    }

    @Test
    void shouldNotBeAvailableWhenDisabled() {
        AvailabilityProperties properties = new AvailabilityProperties();
        properties.setEnabled(false);

        assertThat(properties.isCurrentlyAvailable()).isFalse();
    }

    @Test
    void shouldNotBeAvailableBeforeStartDate() {
        AvailabilityProperties properties = new AvailabilityProperties();
        properties.setEnabled(true);
        properties.setStartDate(LocalDate.now().plusDays(1));

        assertThat(properties.isCurrentlyAvailable()).isFalse();
    }

    @Test
    void shouldNotBeAvailableAfterEndDate() {
        AvailabilityProperties properties = new AvailabilityProperties();
        properties.setEnabled(true);
        properties.setEndDate(LocalDate.now().minusDays(1));

        assertThat(properties.isCurrentlyAvailable()).isFalse();
    }

    @Test
    void shouldBeAvailableWithinWindow() {
        AvailabilityProperties properties = new AvailabilityProperties();
        properties.setEnabled(true);
        properties.setStartDate(LocalDate.now().minusDays(1));
        properties.setEndDate(LocalDate.now().plusDays(1));

        assertThat(properties.isCurrentlyAvailable()).isTrue();
    }
}
