import type { AppModule } from '../../shared/module'

/** Group 5 builds this module. */
function Page() {
  return <><h1>Account</h1><p>Group 5 is building this module.</p></>
}

const module: AppModule = { path: '/core', label: 'Account', Page }
export default module
