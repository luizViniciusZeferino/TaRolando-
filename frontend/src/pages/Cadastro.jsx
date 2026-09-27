import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function Cadastro() {
  const { cadastrar } = useAuth()
  const navegar = useNavigate()

  const [nome, setNome] = useState('')
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [confirmacao, setConfirmacao] = useState('')
  const [erro, setErro] = useState('')
  const [campos, setCampos] = useState(null)
  const [enviando, setEnviando] = useState(false)

  async function aoEnviar(evento) {
    evento.preventDefault()
    setErro('')
    setCampos(null)

    if (senha !== confirmacao) {
      setErro('As senhas não coincidem.')
      return
    }

    setEnviando(true)
    try {
      await cadastrar(nome, email, senha)
      navegar('/', { replace: true })
    } catch (e) {
      setErro(e.message)
      setCampos(e.campos ?? null)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="tela-centralizada">
      <form className="cartao" onSubmit={aoEnviar}>
        <h1 className="marca">Tá<span>Rolando</span></h1>
        <p className="subtitulo">Crie sua conta de cliente.</p>

        {erro && <p className="alerta">{erro}</p>}

        <label>
          Nome
          <input value={nome} onChange={(e) => setNome(e.target.value)} required />
          {campos?.nome && <span className="erro-campo">{campos.nome}</span>}
        </label>

        <label>
          Email
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            autoComplete="email"
            required
          />
          {campos?.email && <span className="erro-campo">{campos.email}</span>}
        </label>

        <label>
          Senha
          <input
            type="password"
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
            autoComplete="new-password"
            minLength={6}
            required
          />
          {campos?.senhaHash && <span className="erro-campo">{campos.senhaHash}</span>}
        </label>

        <label>
          Confirme a senha
          <input
            type="password"
            value={confirmacao}
            onChange={(e) => setConfirmacao(e.target.value)}
            autoComplete="new-password"
            required
          />
        </label>

        <button type="submit" disabled={enviando}>
          {enviando ? 'Criando conta...' : 'Criar conta'}
        </button>

        <p className="rodape-form">
          Já tem conta? <Link to="/login">Entrar</Link>
        </p>
      </form>
    </div>
  )
}
