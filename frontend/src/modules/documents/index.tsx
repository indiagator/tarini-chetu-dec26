import type { AppModule } from '../../shared/module'

/** Group 1 builds this module. */
function Page() {
  return <><h1>Documents</h1><p>Group 1 is building this module.</p></>
}

const module: AppModule = { path: '/documents', label: 'Documents', Page }
export default module
