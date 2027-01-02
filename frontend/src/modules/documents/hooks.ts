import { useEffect, useState } from 'react'
import { documentsApi } from './api'

/** What a page gets from a loading hook: nothing yet (loading), the data, or an error message. */
export interface Loaded<T> { data?: T; error?: string }

/** Calls `load` when the page opens and again when any of `inputs` changes; an older answer never overwrites a newer one. */
function useLoad<T>(load: () => Promise<T>, inputs: unknown[]): Loaded<T> {
  const [state, setState] = useState<Loaded<T>>({})
  useEffect(() => {
    let current = true
    setState({})
    load().then(
      data => { if (current) setState({ data }) },
      (e: Error) => { if (current) setState({ error: e.message }) },
    )
    return () => { current = false }
  }, inputs)
  return state
}

export const useDocuments = (orderId: string, status: string) =>
  useLoad(() => documentsApi.documents(orderId, status).then(page => page.items), [orderId, status])

export function useDocument(id: string) {
  const [revision, refresh] = useState(0)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const detail = useLoad(() => documentsApi.document(id), [id, revision])
  async function run(action: () => Promise<unknown>) {
    setBusy(true)
    setMessage('')
    try {
      await action()
      refresh(value => value + 1)
    } catch (e) {
      setMessage((e as Error).message)
    } finally {
      setBusy(false)
    }
  }
  return { ...detail, busy, message, revision,
    upload: (file: File, issued: string, expires: string) => run(() => documentsApi.upload(id, file, issued, expires)),
    review: (reason?: string) => run(() => documentsApi.review(id, reason)),
  }
}

/**
 * The document's file as an address a link can open, fetched with the sign-in token (a plain link cannot carry it).
 * Nothing is fetched while `hasFile` is false. The address is freed when the page closes or the document changes.
 */
export function useDocumentFile(id: string, hasFile: boolean): Loaded<string> {
  const [state, setState] = useState<Loaded<string>>({})
  useEffect(() => {
    setState({})
    if (!hasFile) return
    let current = true
    let url: string | undefined
    documentsApi.fileUrl(id).then(
      made => { if (current) { url = made; setState({ data: made }) } else URL.revokeObjectURL(made) },
      (e: Error) => { if (current) setState({ error: e.message }) },
    )
    return () => { current = false; if (url) URL.revokeObjectURL(url) }
  }, [id, hasFile])
  return state
}

export const useDocumentTypes = () => useLoad(() => documentsApi.types().then(page => page.items), [])

export const useOrders = () => useLoad(() => documentsApi.orders().then(page => page.items), [])

/** Of a checklist: how many papers are done (ACCEPTED) and how many still need something. */
export function progress(documents: { status: string }[]) {
  const accepted = documents.filter(d => d.status === 'ACCEPTED').length
  return { accepted, open: documents.length - accepted }
}
