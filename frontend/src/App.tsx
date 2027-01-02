import { NavLink, Route, Routes } from 'react-router-dom'
import { modules } from './shared/moduleRegistry'
import example from './modules/example'
import integration, { SearchBox } from './modules/integration'

// Keep the training example accessible until it is retired.
const routes = [...modules, example]

export default function App() {
  return (
    <>
      <header>
        <NavLink to="/" className="brand">Agri Platform</NavLink>
        <nav aria-label="Main">
          {routes.map(m => <NavLink key={m.path} to={m.path}>{m.label}</NavLink>)}
        </nav>
        <SearchBox />
      </header>
      <main>
        <Routes>
          <Route path="/" element={<integration.Page />} />
          {routes.map(m => <Route key={m.path} path={`${m.path}/*`} element={<m.Page />} />)}
          <Route path="*" element={<h1>Page not found</h1>} />
        </Routes>
      </main>
    </>
  )
}
