import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../auth/AuthContext'
import { sessaoInvalida } from '../../api/http'
import {
  alterarSenhaEstabelecimento,
  atualizarDadosEstabelecimento,
  buscarMeuEstabelecimento
} from '../../api/tarolando'
import FormSenha from '../../components/FormSenha'

// Configurações da conta do estabelecimento, aberta pela engrenagem do painel
export default function ContaEstabelecimento() {
  const { sair } = useAuth()

  const [conta, setConta] = useState(null)
  const [erroCarregar, setErroCarregar] = useState('')

  const tratarSessao = useCallback(
    (e) => {
      if (sessaoInvalida(e.status)) {
        sair()
        return true
      }
      return false
    },
    [sair]
  )

  useEffect(() => {
    let ativo = true
    buscarMeuEstabelecimento()
      .then((c) => ativo && setConta(c))
      .catch((e) => ativo && !tratarSessao(e) && setErroCarregar(e.message))
    return () => {
      ativo = false
    }
  }, [tratarSessao])

  return (
    <div className="pagina">
      <header className="topo">
        <h1 className="marca marca-pequena">Tá<span>Rolando</span></h1>
        <Link to="/estabelecimento" className="botao-secundario">
          Voltar
        </Link>
      </header>

      <main>
        <div className="cabecalho-secao">
          <h2>Minha conta</h2>
        </div>

        {erroCarregar && <p className="alerta">{erroCarregar}</p>}
        {!conta && !erroCarregar && <p className="aviso">Carregando...</p>}

        {conta && (
          <>
            <FormDados conta={conta} onSalvo={setConta} tratarSessao={tratarSessao} />
            <FormSenha alterarSenha={alterarSenhaEstabelecimento} tratarSessao={tratarSessao} />
          </>
        )}
      </main>
    </div>
  )
}

const CAMPOS = ['nome', 'categoria', 'endereco', 'telefone']

function valoresDe(conta) {
  return Object.fromEntries(CAMPOS.map((c) => [c, conta[c] ?? '']))
}

function FormDados({ conta, onSalvo, tratarSessao }) {
  const [form, setForm] = useState(() => valoresDe(conta))
  const [erro, setErro] = useState('')
  const [campos, setCampos] = useState(null)
  const [sucesso, setSucesso] = useState('')
  const [salvando, setSalvando] = useState(false)

  const original = valoresDe(conta)
  const semMudanca = CAMPOS.every((c) => form[c].trim() === original[c])

  function alterar(campo) {
    return (evento) => setForm((atual) => ({ ...atual, [campo]: evento.target.value }))
  }

  async function aoEnviar(evento) {
    evento.preventDefault()
    setErro('')
    setCampos(null)
    setSucesso('')
    setSalvando(true)
    try {
      const atualizada = await atualizarDadosEstabelecimento(
        Object.fromEntries(CAMPOS.map((c) => [c, form[c].trim()]))
      )
      onSalvo(atualizada)
      setForm(valoresDe(atualizada))
      setSucesso('Dados atualizados.')
    } catch (e) {
      if (!tratarSessao(e)) {
        setErro(e.message)
        setCampos(e.campos ?? null)
      }
    } finally {
      setSalvando(false)
    }
  }

  return (
    <form className="cartao-form" onSubmit={aoEnviar}>
      <h3>Dados do local</h3>

      {erro && <p className="alerta">{erro}</p>}
      {sucesso && <p className="sucesso">{sucesso}</p>}

      <label>
        Nome do local
        <input value={form.nome} onChange={alterar('nome')} maxLength={120} required />
        {campos?.nome && <span className="erro-campo">{campos.nome}</span>}
      </label>

      <label>
        Categoria
        <input value={form.categoria} onChange={alterar('categoria')} maxLength={255} placeholder="bar, balada, restaurante..." />
        {campos?.categoria && <span className="erro-campo">{campos.categoria}</span>}
      </label>

      <label>
        Endereço
        <input value={form.endereco} onChange={alterar('endereco')} maxLength={255} />
        {campos?.endereco && <span className="erro-campo">{campos.endereco}</span>}
      </label>

      <label>
        Telefone
        <input type="tel" value={form.telefone} onChange={alterar('telefone')} maxLength={255} placeholder="(16) 99999-1234" />
        {campos?.telefone && <span className="erro-campo">{campos.telefone}</span>}
      </label>

      <label>
        Email
        <input type="email" value={conta.email} disabled />
        <span className="discreto">Por enquanto o email não pode ser alterado.</span>
      </label>

      <div className="acoes-form">
        <button type="submit" disabled={salvando || semMudanca}>
          {salvando ? 'Salvando...' : 'Salvar dados'}
        </button>
      </div>
    </form>
  )
}
