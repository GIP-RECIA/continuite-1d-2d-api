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
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'

type DownloadState = 'idle' | 'loading' | 'not-found' | 'error'

const { t } = useI18n()

const state = ref<DownloadState>('idle')

function extractFileName(contentDisposition: string | null): string {
  const match = contentDisposition?.match(/filename="(.+)"/)
  return match?.[1] ?? 'export.zip'
}

async function downloadExport() {
  state.value = 'loading'

  try {
    const response = await fetch(`${import.meta.env.VITE_API_URI}/api/export`, { credentials: 'include' })

    if (response.status === 404) {
      state.value = 'not-found'
      return
    }
    if (!response.ok) {
      state.value = 'error'
      return
    }

    const blob = await response.blob()
    const objectUrl = URL.createObjectURL(blob)

    const link = document.createElement('a')
    link.href = objectUrl
    link.download = extractFileName(response.headers.get('Content-Disposition'))
    document.body.appendChild(link)
    link.click()
    link.remove()
    URL.revokeObjectURL(objectUrl)

    state.value = 'idle'
  }
  catch (e) {
    console.error('Échec de la récupération de l\'export', e)
    state.value = 'error'
  }
}
</script>

<template>
  <div class="export-download">
    <p>{{ t('export.intro') }}</p>

    <button
      type="button"
      class="btn-primary"
      :disabled="state === 'loading'"
      @click="downloadExport"
    >
      {{ state === 'loading' ? t('export.loadingButton') : t('export.downloadButton') }}
    </button>

    <p
      v-if="state === 'not-found'"
      class="export-download__not-found"
      role="status"
    >
      {{ t('export.notFound') }}
    </p>
    <p
      v-else-if="state === 'error'"
      class="export-download__error"
      role="alert"
    >
      {{ t('export.error') }}
    </p>
  </div>
</template>

<style scoped>
.export-download {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 16px;
}
</style>
