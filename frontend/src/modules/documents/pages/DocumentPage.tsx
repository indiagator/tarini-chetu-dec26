import { Link, useParams } from 'react-router-dom'
import { useDocument, useDocumentFile } from '../hooks'

export default function DocumentPage() {
  const { id = '' } = useParams()
  return <DocumentPanel key={id} id={id} />
}

function DocumentPanel({ id }: { id: string }) {
  const { data: doc, error, busy, message, upload, review } = useDocument(id)
  const file = useDocumentFile(id, !!doc?.fileName)
  if (error) return <p role="alert">{error}</p>
  if (!doc) return <p>Loading…</p>
  return (
    <>
      <p><Link to={`/documents?orderId=${doc.orderId}`}>← This order's checklist</Link></p>
      <h2>{doc.typeName} <span className="status">{doc.status}</span></h2>
      <dl className="facts">
        <dt>Order</dt><dd><Link to={`/orders/orders/${doc.orderId}`}>Open the order</Link></dd>
        <dt>File</dt>
        <dd>{!doc.fileName ? 'Not uploaded yet' : file.error ? <span role="alert">{file.error}</span>
          : !file.data ? 'Loading file…' : <>
            <a href={file.data} target="_blank" rel="noreferrer">Preview {doc.fileName}</a>
            {' · '}<a href={file.data} download={doc.fileName}>Download</a>
          </>}</dd>
        {doc.certificate && <>
          <dt>Issued</dt><dd>{doc.issuedOn ?? '—'}</dd>
          <dt>Expires</dt><dd>{doc.expiresOn ?? '—'} {doc.expired && <strong>Expired</strong>}</dd>
        </>}
        {doc.reason && <><dt>Why rejected</dt><dd>{doc.reason}</dd></>}
      </dl>
      {message && <p role="alert">{message}</p>}
      {busy && <p role="status">Saving…</p>}
      {doc.canUpload && <form onSubmit={event => {
        event.preventDefault()
        const data = new FormData(event.currentTarget)
        void upload(data.get('file') as File, String(data.get('issued') ?? ''), String(data.get('expires') ?? ''))
      }}>
        <fieldset disabled={busy}>
          <legend>{doc.fileName ? 'Replace file' : 'Upload file'}</legend>
          <p><label>PDF, PNG or JPEG up to 5 MB <input required type="file" name="file"
            accept="application/pdf,image/png,image/jpeg" /></label></p>
          {doc.certificate && <p>
            <label>Issue date <input required type="date" name="issued" /></label>{' '}
            <label>Expiry date <input required type="date" name="expires" /></label>
          </p>}
          <button type="submit">Upload for review</button>
        </fieldset>
      </form>}
      {doc.canReview && <form onSubmit={event => {
        event.preventDefault()
        void review(String(new FormData(event.currentTarget).get('reason')).trim())
      }}>
        <fieldset disabled={busy}>
          <legend>Review document</legend>
          <button type="button" disabled={doc.expired || !file.data} onClick={() => void review()}>Accept</button>
          <p><label>Reason for rejection <input required name="reason" /></label>{' '}
            <button type="submit">Reject</button></p>
        </fieldset>
      </form>}
    </>
  )
}
