import { api, upload, objectUrl, query, type Paged } from '../../shared/api'
import type { DocumentDetail, DocumentType, OrderName, TradeDocument } from './types'

/** Documents' calls to the backend. Hooks use these; pages never do. */
export const documentsApi = {
  documents: (orderId: string, status: string) =>
    api<Paged<TradeDocument>>(`/documents/trade-documents${query({ orderId, status, size: '50' })}`),
  upload: (id: string, file: File, issuedOn: string, expiresOn: string) =>
    upload<TradeDocument>(`/documents/trade-documents/${id}/file${query({ issuedOn, expiresOn })}`, file),
  review: (id: string, reason?: string) =>
    api<TradeDocument>(`/documents/trade-documents/${id}/${reason === undefined ? 'accept' : 'reject'}`,
      { method: 'POST', body: reason === undefined ? undefined : { reason } }),
  document: (id: string) => api<DocumentDetail>(`/documents/trade-documents/${id}`),
  /** The document's file as an object URL (section 4); the hook that asks for it revokes it. */
  fileUrl: (id: string) => objectUrl(`/documents/trade-documents/${id}/file`),
  types: () => api<Paged<DocumentType>>('/documents/document-types'),
  /** Orders' list, to choose an order and show its number. */
  orders: () => api<Paged<OrderName>>('/orders/orders?size=50'),
}
