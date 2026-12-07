/* eslint-disable node/prefer-global/process */
import type { ConfigEnv } from 'vite'
import { readFileSync } from 'node:fs'
import { fileURLToPath, URL } from 'node:url'
import VueI18nPlugin from '@intlify/unplugin-vue-i18n/vite'
import vue from '@vitejs/plugin-vue'
import { defineConfig, loadEnv } from 'vite'
import vueDevTools from 'vite-plugin-vue-devtools'
import { parseString } from 'xml2js'

// https://vitejs.dev/config/
export default ({ mode }: ConfigEnv) => {
  const env = loadEnv(mode, process.cwd())

  const {
    VITE_APP_NAME,
    VITE_BASE_URI,
    VITE_ALLOWED_HOSTS,
    VITE_PROXY_API_URL,
  } = env

  const appName = JSON.stringify(VITE_APP_NAME)

  const backVersion = (): string => {
    let version
    const pomXml = readFileSync('./pom.xml', 'utf8')
    parseString(pomXml, (err, result) => {
      if (err)
        console.error(err)
      else version = result.project.version[0]
    })

    return JSON.stringify(version)
  }

  return defineConfig({
    base: `${VITE_BASE_URI}/ui`,
    root: './src/main/webapp',
    envDir: '../../../',
    plugins: [
      vue({
        template: {
          compilerOptions: {
            isCustomElement: tag => [
              'r-page-layout',
              'r-header',
              'r-footer',
            ].includes(tag),
          },
        },
      }),
      VueI18nPlugin({
        include: [
          fileURLToPath(new URL('./src/main/webapp/src/locales/**', import.meta.url)),
        ],
      }),
      vueDevTools(),
    ],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src/main/webapp/src', import.meta.url)),
      },
    },
    server: {
      allowedHosts: JSON.parse(VITE_ALLOWED_HOSTS ?? '[]'),
      proxy: {
        '^(?:/[^/]+)*/(?=api|app)': {
          target: VITE_PROXY_API_URL,
          changeOrigin: true,
          // retire un eventuel prefixe de dev (ex: /claire ou /claire/continuite-1d-2d-api)
          // avant de transmettre au back, qui lui n'expose que /api et /app a la racine
          rewrite: path => path.replace(/^(?:\/[^/]+)*(?=\/(api|app))/, ''),
        },
      },
    },
    define: {
      __APP_NAME__: appName,
      __BACK_VERSION__: backVersion(),
    },
  })
}
