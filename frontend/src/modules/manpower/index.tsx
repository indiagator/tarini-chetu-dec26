import type { AppModule } from '../../shared/module'

/** Group 3 builds this module. */
function Page() {
  return <><h1>Manpower</h1><p>Group 3 is building this module.</p></>
}

const module: AppModule = { path: '/manpower', label: 'Manpower', Page }
export default module
