import { createContext, useContext, useMemo, useState } from 'react'
import { lerToken, lerPapel, salvarSessao, apagarToken, CLIENTE, ESTABELECIMENTO } from '../api/http'
import * as api from '../api/tarolando'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [sessao, setSessao] = useState(() => ({ token: lerToken(), papel: lerPapel() }))

  const valor = useMemo(() => {
    function abrirSessao(token, papel) {
      salvarSessao(token, papel)
      setSessao({ token, papel })
    }

    return {
      token: sessao.token,
      papel: sessao.papel,
      autenticado: Boolean(sessao.token),

      async entrar(email, senha) {
        const dados = await api.login(email, senha)
        abrirSessao(dados.token, CLIENTE)
      },

      // Cadastra e já entra, para o cliente não digitar a senha duas vezes
      async cadastrar(nome, email, senha) {
        await api.cadastrarCliente(nome, email, senha)
        const dados = await api.login(email, senha)
        abrirSessao(dados.token, CLIENTE)
      },

      async entrarEstabelecimento(email, senha) {
        const dados = await api.loginEstabelecimento(email, senha)
        abrirSessao(dados.token, ESTABELECIMENTO)
      },

      async cadastrarEstabelecimento(dadosCadastro) {
        await api.cadastrarEstabelecimento(dadosCadastro)
        const dados = await api.loginEstabelecimento(dadosCadastro.email, dadosCadastro.senha)
        abrirSessao(dados.token, ESTABELECIMENTO)
      },

      sair() {
        apagarToken()
        setSessao({ token: null, papel: null })
      }
    }
  }, [sessao])

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const contexto = useContext(AuthContext)
  if (!contexto) throw new Error('useAuth precisa estar dentro de <AuthProvider>')
  return contexto
}
