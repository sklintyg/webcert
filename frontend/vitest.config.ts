import path from 'path'
import type { ViteUserConfig } from 'vitest/config'
import { coverageConfigDefaults, defineProject } from 'vitest/config'

export default defineProject({
  resolve: {
    alias: {
      '@inera/ids-design': path.resolve(__dirname, './node_modules/@inera/ids-design'),
    },
  },
  test: {
    css: false,
    deps: {
      inline: ['@inera/ids-react'],
    },
    globals: true,
    // The test files a worker runs share their modules, so the store's module graph is loaded once
    // per worker, not once per file. The environment and src/setupTests.ts reset what a file leaves
    // behind; a test that patches a global uses vi.spyOn or vi.stubGlobal, and not vi.mock on a
    // module other files use, so that the reset can undo it.
    isolate: false,
    environment: './vitest.environment.config.ts',
    include: ['./src/**/*.{test,spec}.?(c|m)[jt]s?(x)'],
    setupFiles: ['src/setupTests.ts'],
    silent: process.env.CI === 'true',
    // Off by default; the frontendTest task (app/build.gradle) turns it on on CI or when `sonar`
    // is requested, and writes coverage/lcov.info, which the Sonar analysis reads (`./gradlew
    // sonar`, the root build.gradle).
    coverage: {
      // The app's sources alone: not the workspace packages, the root configuration files or the
      // test support under src. An exclude replaces vitest's defaults, which leave out the test
      // files and .d.ts files, so they are kept.
      include: ['src/**/*.{ts,tsx}'],
      exclude: [...coverageConfigDefaults.exclude, 'src/faker/**', 'src/setupTests.ts', 'src/store/test/**'],
      // Paths relative to the repository root (SF:frontend/src/…), where the analysis runs from.
      reporter: [['lcov', { projectRoot: path.resolve(__dirname, '..') }], 'text-summary'],
      thresholds: {
        branches: 80,
        lines: 80,
        functions: 75,
        statements: 80,
      },
    },
  },
} as ViteUserConfig)
