import { Navigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { ESTABELECIMENTO } from '../api/http'

// `papel` diz qual área é esta. Sem sessão, ou logado com o papel errado,
// o usuário vai para o login correspondente — as duas áreas não se misturam.
export default function RotaProtegida({ papel, children }) {
  const { autenticado, papel: papelAtual } = useAuth()

  const telaDeLogin = papel === ESTABELECIMENTO ? '/estabelecimento/login' : '/login'

  if (!autenticado) return <Navigate to={telaDeLogin} replace />
  if (papelAtual !== papel) return <Navigate to={telaDeLogin} replace />

  return children
}
