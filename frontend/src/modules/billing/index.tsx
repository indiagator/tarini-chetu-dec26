import type { AppModule } from '../../shared/module'

/** Group 8 builds this module. */
function Page() {
  return <><h1>Billing</h1><p>Group 8 is building this module.</p></>
}

const module: AppModule = { path: '/billing', label: 'Billing', Page }
export default module
