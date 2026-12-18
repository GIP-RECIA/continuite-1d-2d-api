<!--
 Copyright © 2026 GIP-RECIA (https://www.recia.fr/)

 Licensed under the Apache License, Version 2.0 (the "License");
 you may not use this file except in compliance with the License.
 You may obtain a copy of the License at

     http://www.apache.org/licenses/LICENSE-2.0

 Unless required by applicable law or agreed to in writing, software
 distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and
 limitations under the License.
-->

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import ExportDownload from '@/components/ExportDownload.vue'
import { initConfiguration, useConfiguration } from '@/composables/useConfiguration'

import '@gip-recia/ui-webcomponents/dist/r-page-layout.js'

const { configuration, isInit } = useConfiguration()
const { t } = useI18n()

const appName = __APP_NAME__

const backLink = computed(() => ({
  href: '/portail',
  name: t('app.backToPortal'),
}))

onMounted(() => {
  initConfiguration().catch((e) => {
    console.error('Échec du chargement de la configuration extended-uPortal', e)
  })
})
</script>

<template>
  <header>
    <r-header
      v-if="isInit"
      :service-name="appName"
      v-bind="configuration!.front.extendedUportal?.header?.props"
    />
  </header>

  <main
    id="main"
    tabindex="-1"
  >
    <div class="container">
      <r-page-layout
        :back-link="JSON.stringify(backLink)"
        :page-title="t('app.pageTitle')"
      >
        <ExportDownload />
      </r-page-layout>
    </div>
  </main>

  <footer>
    <r-footer
      v-if="isInit"
      v-bind="configuration!.front.extendedUportal?.footer?.props"
    />
  </footer>
</template>

<style scoped>
header {
  min-height: var(--recia-header-height, 68px);
}
</style>

<style>
@media (width >= 768px) {
  body {
    margin-left: var(--recia-drawer-width, 72px);
  }
}
</style>
