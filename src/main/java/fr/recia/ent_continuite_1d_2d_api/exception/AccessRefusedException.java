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
package fr.recia.ent_continuite_1d_2d_api.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * Etend AuthenticationException (pas RuntimeException) : levee depuis casUserDetailsService,
 * pendant l'authentification CAS elle-meme - doit etre routee vers l'AuthenticationFailureHandler,
 * pas vers le GlobalExceptionHandler (@ControllerAdvice, qui n'intercepte que les controllers).
 */
public class AccessRefusedException extends AuthenticationException {

    public AccessRefusedException(String uid) {
        super("Access refused for " + uid + " : not enrolled in sixth grade");
    }
}
