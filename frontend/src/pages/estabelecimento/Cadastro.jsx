import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../auth/AuthContext'

const INICIAL = {
  nome: '',
  email: '',
  senha: '',
  categoria: '',
  endereco: '',
  telefone: '',
  fotoUrl: ''
}

export default function CadastroEstabelecimento() {
  const { cadastrarEstabelecimento } = useAuth()
  const navegar = useNavigate()

  const [form, setForm] = useState(INICIAL)
  const [confirmacao, setConfirmacao] = useState('')
  const [erro, setErro] = useState('')
  const [campos, setCampos] = useState(null)
  const [enviando, setEnviando] = useState(false)

  function alterar(campo) {
    return (evento) => setForm((atual) => ({ ...atual, [campo]: evento.target.value }))
  }

  async function aoEnviar(evento) {
    evento.preventDefault()
    setErro('')
    setCampos(null)

    if (form.senha !== confirmacao) {
      setErro('As senhas não coincidem.')
      return
    }

    setEnviando(true)
    try {
      await cadastrarEstabelecimento(form)
      navegar('/estabelecimento', { replace: true })
    } catch (e) {
      setErro(e.message)
      setCampos(e.campos ?? null)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="tela-centralizada">
      <form className="cartao cartao-largo" onSubmit={aoEnviar}>
        <h1 className="marca">Tá<span>Rolando</span></h1>
        <p className="subtitulo">Cadastre seu estabelecimento.</p>

        {erro && <p className="alerta">{erro}</p>}

        <label>
          Nome do local
          <input value={form.nome} onChange={alterar('nome')} required />
          {campos?.nome && <span className="erro-campo">{campos.nome}</span>}
        </label>

        <label>
          Email
          <input type="email" value={form.email} onChange={alterar('email')} autoComplete="email" required />
          {campos?.email && <span className="erro-campo">{campos.email}</span>}
        </label>

        <div className="linha">
          <label>
            Senha
            <input
              type="password"
              value={form.senha}
              onChange={alterar('senha')}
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
        </div>

        <div className="linha">
          <label>
            Categoria
            <input value={form.categoria} onChange={alterar('categoria')} placeholder="bar, balada, restaurante..." />
          </label>

          <label>
            Telefone
            <input value={form.telefone} onChange={alterar('telefone')} placeholder="(16) 99999-1234" />
          </label>
        </div>

        <label>
          Endereço
          <input value={form.endereco} onChange={alterar('endereco')} placeholder="Rua, número - bairro/cidade" />
        </label>

        <label>
          URL da foto
          <input value={form.fotoUrl} onChange={alterar('fotoUrl')} placeholder="https://..." />
        </label>

        <button type="submit" disabled={enviando}>
          {enviando ? 'Cadastrando...' : 'Cadastrar estabelecimento'}
        </button>

        <p className="rodape-form">
          Já tem cadastro? <Link to="/estabelecimento/login">Entrar</Link>
        </p>
      </form>
    </div>
  )
}
