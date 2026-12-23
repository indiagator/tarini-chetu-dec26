import type { ComponentType } from 'react'

/** What each module gives the app: its menu label, its address and its first page. */
export interface AppModule { path: string; label: string; Page: ComponentType }
