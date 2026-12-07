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
package fr.recia.ent_continuite_1d_2d_api.client;

public interface PrimotTransferClient {

    /**
     * Ouvre l'export PrimOT pour l'INE donne. Valide le statut de la reponse PrimOT immediatement
     * (leve les exceptions metier ici, de maniere synchrone) - important pour que l'appelant puisse
     * encore choisir le code HTTP de sa propre reponse avant de l'engager vers le client.
     * L'appelant doit fermer le PrimotExport retourne (try-with-resources).
     */
    PrimotExport open(String ine);
}
