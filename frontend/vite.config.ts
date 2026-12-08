import legacy from '@vitejs/plugin-legacy'
import react from '@vitejs/plugin-react'
import { createHash } from 'node:crypto'
import type { Plugin, ProxyOptions, UserConfig } from 'vite'
import { defineConfig, loadEnv } from 'vite'

/**
 * Writes the build's id into index.html as <meta name="webcert-build" content="<id>">, which the
 * backend's FrontendBuild reads at startup: a short hash of the sorted names of every file the
 * build emits, the modern and the legacy chunks, the CSS and the hashed assets. Each name carries
 * its content's hash, so a change to any of them changes the id, and a build of an unchanged tree
 * gives the same one. The legacy plugin's output is generated before the modern one, whose
 * index.html this writes, so each output's names are collected as it is generated, in
 * generateBundle and again in transformIndexHtml, which Vite runs after the normal plugins: the
 * legacy output's polyfills chunk, which plugin-legacy adds in its own generateBundle after this
 * one's, reaches the set only there. The set is cleared at each build's start.
 */
const webcertBuild = (): Plugin => {
  const names = new Set<string>()
  return {
    name: 'webcert-build',
    apply: 'build',
    buildStart() {
      names.clear()
    },
    generateBundle(_options, bundle) {
      Object.keys(bundle).forEach((name) => names.add(name))
    },
    transformIndexHtml: {
      order: 'post',
      handler(_html, { bundle }) {
        Object.keys(bundle ?? {}).forEach((name) => names.add(name))
        const id = createHash('sha256')
          .update([...names].sort().join('\n'))
          .digest('hex')
          .slice(0, 16)
        return [{ tag: 'meta', attrs: { name: 'webcert-build', content: id }, injectTo: 'head' }]
      },
    },
  }
}

export default ({ mode }: UserConfig) => {
  process.env = { ...process.env, ...loadEnv(mode ?? 'development', process.cwd()) }

  const hmr = !(process.env.VITE_HMR === 'false')
  const host = process.env.VITE_HOST ?? 'localhost'

  // The backend's prefixes in SpaPaths.java but the four no browser reaches: server-error,
  // services, internalapi and actuator. ViteProxyPrefixesTest pins the list.
  const proxy = [
    '/fake',
    '/api',
    '/moduleapi',
    '/testability',
    '/visa',
    '/v2',
    '/webcert',
    '/saml2',
    '/logout',
    '/login',
    '/authtestability',
    '/stubs',
    '/maillink',
    '/web',
    '/v1',
    '/v3',
    '/swagger-ui',
    '/swagger-ui.html',
    '/webjars',
  ].reduce<Record<string, string | ProxyOptions>>(
    (result, route) => ({
      ...result,
      [route]: {
        secure: false,
        target: process.env.VITE_API_TARGET ?? 'https://webcert-devtest.intyg.nordicmedtest.se',
        cookieDomainRewrite: { '*': '' },
        protocolRewrite: 'https',
        changeOrigin: true,
        autoRewrite: true,
      },
    }),
    {}
  )

  return defineConfig({
    plugins: [react(), webcertBuild()].concat(
      process.env.LEGACY_SUPPORT !== 'false'
        ? legacy({
            targets: ['defaults', 'not IE 11'],
          })
        : []
    ),
    build: {
      // :app:processResources packs the bundle into app.jar under static/.
      outDir: '../app/src/main/resources/static',
      emptyOutDir: true,
    },
    server: {
      host,
      port: 3000,
      proxy,
      strictPort: true,
      allowedHosts: true,
      hmr: hmr
        ? {
            host: process.env.VITE_WS_HOST ?? 'wc.localtest.me',
            protocol: process.env.VITE_WS_PROTOCOL ?? 'ws',
          }
        : false,
    },
  })
}
