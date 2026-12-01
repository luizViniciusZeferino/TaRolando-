import { useState } from 'react'

// Troca de senha usada nas telas de conta do cliente e do estabelecimento;
// cada uma passa a função da API que altera a senha do seu tipo de conta
export default function FormSenha({ alterarSenha, tratarSessao }) {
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
      await alterarSenha(senhaAtual, novaSenha)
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
