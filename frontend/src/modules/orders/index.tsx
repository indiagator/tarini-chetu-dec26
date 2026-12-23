import type { AppModule } from '../../shared/module'

/** Group 4 builds this module. */
function Page() {
  return <><h1>Orders</h1><p>Group 4 is building this module.</p></>
}

const module: AppModule = { path: '/orders', label: 'Orders', Page }
export default module
