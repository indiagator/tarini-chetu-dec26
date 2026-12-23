import { useCallback, useEffect, useState } from 'react'
import { api, money, type Paged } from '../../shared/api'
import type { AppModule } from '../../shared/module'

interface Note { id: string; title: string; priceMinor: number; currency: string }

/** Fetching lives in a hook; the page only shows what it returns. */
function useNotes() {
  const [notes, setNotes] = useState<Note[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const load = useCallback(() => {
    api<Paged<Note>>('/example/notes').then(p => { setNotes(p.items); setError(null) }).catch((e: Error) => setError(e.message))
  }, [])
  useEffect(load, [load])
  const add = async (title: string, rupees: number) => {
    try {
      await api('/example/notes', { method: 'POST', body: { title, priceMinor: Math.round(rupees * 100) } })
      load()
      return true
    } catch (e) { setError((e as Error).message); return false }
  }
  return { notes, error, add }
}

function Page() {
  const { notes, error, add } = useNotes()
  const [title, setTitle] = useState('')
  const [rupees, setRupees] = useState('')
  return (
    <>
      <h1>Example module</h1>
      <p>Copy this module's shape, then build your own. It will be removed before 6 January.</p>
      <form onSubmit={async e => { e.preventDefault(); if (await add(title, Number(rupees))) { setTitle(''); setRupees('') } }}>
        <label>Title <input value={title} onChange={e => setTitle(e.target.value)} /></label>
        <label>Price in rupees <input type="number" min="0" step="0.01" value={rupees} onChange={e => setRupees(e.target.value)} /></label>
        <button>Add note</button>
      </form>
      {error && <p role="alert">{error}</p>}
      {notes === null && !error && <p>Loading…</p>}
      {notes?.length === 0 && <p>No notes yet.</p>}
      <ul>{notes?.map(n => <li key={n.id}>{n.title}: {money(n.priceMinor, n.currency)}</li>)}</ul>
    </>
  )
}

const module: AppModule = { path: '/example', label: 'Example', Page }
export default module
