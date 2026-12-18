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
import { computed, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useConfiguration } from '@/composables/useConfiguration'

type DownloadState = 'checking' | 'idle' | 'loading' | 'not-found' | 'not-eligible' | 'error'

const { t } = useI18n()
const { configuration, isInit } = useConfiguration()

function waitForInit(): Promise<void> {
  if (isInit.value)
    return Promise.resolve()
  return new Promise((resolve) => {
    const timeout = setTimeout(resolve, 5000)
    watch(isInit, (value) => {
      if (value) {
        clearTimeout(timeout)
        resolve()
      }
    })
  })
}

const state = ref<DownloadState>('checking')

const knownBeforeClick = ref(false)
onMounted(async () => {
  const params = new URLSearchParams(window.location.search)
  const error = params.get('error')

  if (error === 'not-eligible' || error === 'technical') {
    await waitForInit()
    state.value = error === 'not-eligible'
      ? 'not-eligible'
      : 'error'
    knownBeforeClick.value = true
    return
  }

  await waitForInit()
  state.value = 'idle'
})

// repli si /api/config n'a pas encore repondu (ou a echoue) - jamais de texte casse a l'affichage
const deadlineDate = computed(() => configuration.value?.export.deadlineDate ?? '31/12/2026')

// optimiste tant que la config n'a pas repondu : le back reste de toute facon le vrai garde-fou
const isAvailable = computed(() => configuration.value?.available ?? true)

function extractFileName(contentDisposition: string | null): string {
  const match = contentDisposition?.match(/filename="(.+)"/)
  return match?.[1] ?? 'export.zip'
}

async function downloadExport() {
  state.value = 'loading'

  const exportUrl = `${import.meta.env.VITE_API_URI}/api/export`

  try {
    const response = await fetch(exportUrl, { credentials: 'include', redirect: 'manual' })

    if (response.type === 'opaqueredirect') {
      window.location.href = exportUrl
      return
    }

    if (response.status === 404) {
      state.value = 'not-found'
      return
    }
    if (response.status === 403) {
      state.value = 'not-eligible'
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
  <div
    class="export-download"
    :aria-busy="state === 'checking' || state === 'loading'"
  >
    <template v-if="isAvailable">
      <p
        v-if="state === 'checking'"
        class="sr-only"
        role="status"
      >
        {{ t('app.loading') }}
      </p>

      <template v-else-if="!knownBeforeClick">
        <p>{{ t('export.intro', { date: deadlineDate }) }}</p>

        <button
          type="button"
          class="btn-primary"
          :disabled="state === 'loading'"
          @click="downloadExport"
        >
          {{ state === 'loading' ? t('export.loadingButton') : t('export.downloadButton') }}
        </button>
      </template>

      <p
        v-if="state === 'not-found'"
        class="export-download__not-found"
        role="status"
      >
        {{ t('export.notFound') }}
      </p>
      <p
        v-else-if="state === 'not-eligible'"
        class="export-download__not-eligible"
        role="status"
      >
        {{ t('export.notEligible') }}
      </p>
      <p
        v-else-if="state === 'error'"
        class="export-download__error"
        role="alert"
      >
        {{ t('export.error') }}
      </p>
    </template>

    <p
      v-else
      class="export-download__not-available"
      role="status"
    >
      {{ t('export.notAvailable') }}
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

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
  border: 0;
}
</style>
