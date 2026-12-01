import { Navigate, Route, Routes } from 'react-router-dom'
import RotaProtegida from './components/RotaProtegida'
import { CLIENTE, ESTABELECIMENTO } from './api/http'
import Login from './pages/Login'
import Cadastro from './pages/Cadastro'
import Home from './pages/Home'
import Conta from './pages/Conta'
import LoginEstabelecimento from './pages/estabelecimento/Login'
import CadastroEstabelecimento from './pages/estabelecimento/Cadastro'
import Painel from './pages/estabelecimento/Painel'
import ContaEstabelecimento from './pages/estabelecimento/Conta'

export default function App() {
  return (
    <Routes>
      {/* área do cliente */}
      <Route path="/login" element={<Login />} />
      <Route path="/cadastro" element={<Cadastro />} />
      <Route
        path="/"
        element={
          <RotaProtegida papel={CLIENTE}>
            <Home />
          </RotaProtegida>
        }
      />
      <Route
        path="/conta"
        element={
          <RotaProtegida papel={CLIENTE}>
            <Conta />
          </RotaProtegida>
        }
      />

      {/* área do estabelecimento */}
      <Route path="/estabelecimento/login" element={<LoginEstabelecimento />} />
      <Route path="/estabelecimento/cadastro" element={<CadastroEstabelecimento />} />
      <Route
        path="/estabelecimento"
        element={
          <RotaProtegida papel={ESTABELECIMENTO}>
            <Painel />
          </RotaProtegida>
        }
      />
      <Route
        path="/estabelecimento/conta"
        element={
          <RotaProtegida papel={ESTABELECIMENTO}>
            <ContaEstabelecimento />
          </RotaProtegida>
        }
      />

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
