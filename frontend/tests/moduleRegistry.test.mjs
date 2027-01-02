import assert from 'node:assert/strict'
import test from 'node:test'
import { createElement } from 'react'
import { renderToStaticMarkup } from 'react-dom/server'
import { StaticRouter } from 'react-router-dom'
import { mkdtemp, rm } from 'node:fs/promises'
import { build } from 'vite'

test('Home modules follow the menu order and each route is reachable', async t => {
  const dir = await mkdtemp('./.registry-test-')
  t.after(() => rm(dir, { recursive: true, force: true }))
  await build({
    logLevel: 'silent',
    build: {
      ssr: true, outDir: dir,
      rollupOptions: { input: ['src/App.tsx', 'src/shared/moduleRegistry.ts'] },
    },
  })
  const { modules } = await import('../' + dir + '/moduleRegistry.js')
  const { default: App } = await import('../' + dir + '/App.js')
  Object.defineProperty(globalThis, 'localStorage', { value: { getItem: () => null }, configurable: true })
  const render = path => renderToStaticMarkup(
    createElement(StaticRouter, { location: path }, createElement(App))
  )

  assert.deepEqual(modules.map(m => m.path), [
    '/core', '/catalogue', '/orders', '/documents',
    '/logistics', '/manpower', '/machinery', '/billing',
  ])
  const menu = render('/').match(/<nav[^>]*>(.*?)<\/nav>/)[1]
  let previous = -1
  for (const { path, label } of modules) {
    const index = menu.indexOf(`href="${path}"`)
    assert.ok(index > previous, path)
    previous = index
    const html = render(path)
    assert.ok(html.includes(`>${label}</a>`))
    assert.doesNotMatch(html, /Page not found/)
  }
  assert.doesNotMatch(render('/example'), /Page not found/)
  assert.match(render('/unknown'), /Page not found/)
})
