/** The shapes Documents' web addresses answer (docs/contracts.md, sections 3.4 and 6). */

export type DocumentStatus = 'MISSING' | 'UPLOADED' | 'ACCEPTED' | 'REJECTED'

/** DocumentView. `fileName` is null while MISSING; `reason` is set only when REJECTED. */
export interface TradeDocument {
  id: string; orderId: string; typeCode: string; typeName: string; status: DocumentStatus
  fileName: string | null; reason: string | null
}

export interface DocumentType { id: string; code: string; name: string; appliesWhen: 'ALWAYS' | 'CROSS_BORDER' }

/** The part of Orders' OrderView this module shows. */
export interface OrderName { id: string; orderNumber: string; status: string }

export interface DocumentDetail extends TradeDocument {
  canUpload: boolean
  canReview: boolean
  certificate: boolean
  issuedOn: string | null
  expiresOn: string | null
  expired: boolean
}
