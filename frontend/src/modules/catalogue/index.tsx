import type { AppModule } from '../../shared/module'

/** Group 7 builds this module. */
function Page() {
  return <><h1>Catalogue</h1><p>Group 7 is building this module.</p></>
}

const module: AppModule = { path: '/catalogue', label: 'Catalogue', Page }
export default module
