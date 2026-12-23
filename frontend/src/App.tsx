import { NavLink, Route, Routes } from 'react-router-dom'
import catalogue from './modules/catalogue'
import orders from './modules/orders'
import documents from './modules/documents'
import logistics from './modules/logistics'
import machinery from './modules/machinery'
import manpower from './modules/manpower'
import billing from './modules/billing'
import core from './modules/core'
import example from './modules/example'
import integration from './modules/integration'

/** Shared file: changed only by Integration. Each module adds its own pages in modules/<name>/index.tsx. */
const modules = [catalogue, orders, documents, logistics, machinery, manpower, billing, core, example]

export default function App() {
  return (
    <>
      <header>
        <NavLink to="/" className="brand">Tarini</NavLink>
        <nav aria-label="Main">
          {modules.map(m => <NavLink key={m.path} to={m.path}>{m.label}</NavLink>)}
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<integration.Page />} />
          {modules.map(m => <Route key={m.path} path={`${m.path}/*`} element={<m.Page />} />)}
          <Route path="*" element={<h1>Page not found</h1>} />
        </Routes>
      </main>
    </>
  )
}
