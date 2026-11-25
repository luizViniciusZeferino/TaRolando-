import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { sessaoInvalida } from '../api/http'
import { alterarSenhaCliente, atualizarNomeCliente, buscarMinhaConta } from '../api/tarolando'

// Configurações da conta do cliente, aberta pela engrenagem da Home
export default function Conta() {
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
    buscarMinhaConta()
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
        <Link to="/" className="botao-secundario">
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
            <FormNome conta={conta} onSalvo={setConta} tratarSessao={tratarSessao} />
            <FormSenha tratarSessao={tratarSessao} />
          </>
        )}
      </main>
    </div>
  )
}

function FormNome({ conta, onSalvo, tratarSessao }) {
  const [nome, setNome] = useState(conta.nome)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [salvando, setSalvando] = useState(false)

  const semMudanca = nome.trim() === conta.nome

  async function aoEnviar(evento) {
    evento.preventDefault()
    setErro('')
    setSucesso('')
    setSalvando(true)
    try {
      const atualizada = await atualizarNomeCliente(nome.trim())
      onSalvo(atualizada)
      setNome(atualizada.nome)
      setSucesso('Nome atualizado.')
    } catch (e) {
      if (!tratarSessao(e)) setErro(e.campos?.nome ?? e.message)
    } finally {
      setSalvando(false)
    }
  }

  return (
    <form className="cartao-form" onSubmit={aoEnviar}>
      <h3>Dados pessoais</h3>

      {erro && <p className="alerta">{erro}</p>}
      {sucesso && <p className="sucesso">{sucesso}</p>}

      <label>
        Nome
        <input value={nome} onChange={(e) => setNome(e.target.value)} maxLength={120} required />
      </label>

      <label>
        Email
        <input type="email" value={conta.email} disabled />
        <span className="discreto">Por enquanto o email não pode ser alterado.</span>
      </label>

      <div className="acoes-form">
        <button type="submit" disabled={salvando || semMudanca}>
          {salvando ? 'Salvando...' : 'Salvar nome'}
        </button>
      </div>
    </form>
  )
}

function FormSenha({ tratarSessao }) {
  const [senhaAtual, setSenhaAtual] = useState('')
  const [novaSenha, setNovaSenha] = useState('')
  const [confirmacao, setConfirmacao] = useState('')
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [salvando, setSalvando] = useState(false)

  async function aoEnviar(evento) {
    evento.preventDefault()
    setErro('')
    setSucesso('')

    if (novaSenha !== confirmacao) {
      setErro('A nova senha e a confirmação não coincidem.')
      return
    }
    if (novaSenha === senhaAtual) {
      setErro('A nova senha precisa ser diferente da atual.')
      return
    }

    setSalvando(true)
    try {
      await alterarSenhaCliente(senhaAtual, novaSenha)
      setSenhaAtual('')
      setNovaSenha('')
      setConfirmacao('')
      setSucesso('Senha alterada.')
    } catch (e) {
      if (!tratarSessao(e)) setErro(e.campos?.novaSenha ?? e.message)
    } finally {
      setSalvando(false)
    }
  }

  return (
    <form className="cartao-form" onSubmit={aoEnviar}>
      <h3>Trocar senha</h3>

      {erro && <p className="alerta">{erro}</p>}
      {sucesso && <p className="sucesso">{sucesso}</p>}

      <label>
        Senha atual
        <input
          type="password"
          value={senhaAtual}
          onChange={(e) => setSenhaAtual(e.target.value)}
          autoComplete="current-password"
          required
        />
      </label>

      <label>
        Nova senha
        <input
          type="password"
          value={novaSenha}
          onChange={(e) => setNovaSenha(e.target.value)}
          autoComplete="new-password"
          minLength={6}
          maxLength={72}
          required
        />
      </label>

      <label>
        Confirme a nova senha
        <input
          type="password"
          value={confirmacao}
          onChange={(e) => setConfirmacao(e.target.value)}
          autoComplete="new-password"
          required
        />
      </label>

      <div className="acoes-form">
        <button type="submit" disabled={salvando}>
          {salvando ? 'Salvando...' : 'Trocar senha'}
        </button>
      </div>
    </form>
  )
}
