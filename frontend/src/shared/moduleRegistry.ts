import core from '../modules/core'
import catalogue from '../modules/catalogue'
import orders from '../modules/orders'
import documents from '../modules/documents'
import logistics from '../modules/logistics'
import manpower from '../modules/manpower'
import machinery from '../modules/machinery'
import billing from '../modules/billing'
import type { AppModule } from './module'

/** Display order for the main menu and Home cards. */
export const modules: readonly AppModule[] = [
  core, catalogue, orders, documents, logistics, manpower, machinery, billing,
]
