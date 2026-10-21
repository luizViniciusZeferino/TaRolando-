import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../auth/AuthContext'

export default function LoginEstabelecimento() {
  const { entrarEstabelecimento } = useAuth()
  const navegar = useNavigate()

  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function aoEnviar(evento) {
    evento.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      await entrarEstabelecimento(email, senha)
      navegar('/estabelecimento', { replace: true })
    } catch (e) {
      setErro(e.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="tela-centralizada">
      <form className="cartao" onSubmit={aoEnviar}>
        <h1 className="marca">Tá<span>Rolando</span></h1>
        <p className="subtitulo">Área do estabelecimento.</p>

        {erro && <p className="alerta">{erro}</p>}

        <label>
          Email
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            autoComplete="email"
            required
          />
        </label>

        <label>
          Senha
          <input
            type="password"
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
            autoComplete="current-password"
            required
          />
        </label>

        <button type="submit" disabled={enviando}>
          {enviando ? 'Entrando...' : 'Entrar'}
        </button>

        <p className="rodape-form">
          Ainda não cadastrou seu local? <Link to="/estabelecimento/cadastro">Cadastre-se</Link>
        </p>
        <p className="rodape-form">
          <Link to="/login">Sou cliente</Link>
        </p>
      </form>
    </div>
  )
}
