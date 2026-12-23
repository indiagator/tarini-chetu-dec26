import type { AppModule } from '../../shared/module'

/** Group 2 builds this module. */
function Page() {
  return <><h1>Logistics</h1><p>Group 2 is building this module.</p></>
}

const module: AppModule = { path: '/logistics', label: 'Logistics', Page }
export default module
