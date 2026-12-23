import type { AppModule } from '../../shared/module'

/** Group 6 builds this module. */
function Page() {
  return <><h1>Machinery</h1><p>Group 6 is building this module.</p></>
}

const module: AppModule = { path: '/machinery', label: 'Machinery', Page }
export default module
