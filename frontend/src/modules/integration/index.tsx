import type { AppModule } from '../../shared/module'

/** The home page. Integration builds the dashboard and search here. */
function Page() {
  return <><h1>Tarini</h1><p>One place to trade food, move it, and find the machines and people it takes.</p></>
}

const module: AppModule = { path: '/', label: 'Home', Page }
export default module
