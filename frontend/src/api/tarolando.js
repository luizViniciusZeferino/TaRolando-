import { requisitar } from './http'

// --- autenticação ---

export function login(email, senha) {
  return requisitar('/auth/cliente/login', {
    metodo: 'POST',
    corpo: { email, senha },
    autenticado: false
  })
}

export function cadastrarCliente(nome, email, senha) {
  // O backend recebe a senha em claro no campo senhaHash e faz o bcrypt ao salvar
  return requisitar('/auth/cliente/register', {
    metodo: 'POST',
    corpo: { nome, email, senhaHash: senha },
    autenticado: false
  })
}

export function loginEstabelecimento(email, senha) {
  return requisitar('/auth/estabelecimento/login', {
    metodo: 'POST',
    corpo: { email, senha },
    autenticado: false
  })
}

export function cadastrarEstabelecimento(dados) {
  const { nome, email, senha, endereco, telefone, categoria } = dados
  return requisitar('/auth/estabelecimento/register', {
    metodo: 'POST',
    corpo: { nome, email, senhaHash: senha, endereco, telefone, categoria },
    autenticado: false
  })
}

// --- conta do cliente (sempre a do dono da sessão, por isso sem id) ---

export function buscarMinhaConta() {
  return requisitar('/api/clientes/me')
}

export function atualizarNomeCliente(nome) {
  return requisitar('/api/clientes/me', { metodo: 'PUT', corpo: { nome } })
}

export function alterarSenhaCliente(senhaAtual, novaSenha) {
  return requisitar('/api/clientes/me/senha', { metodo: 'PUT', corpo: { senhaAtual, novaSenha } })
}

// --- estabelecimentos ---

export function buscarEstabelecimentos() {
  return requisitar('/api/estabelecimentos/estabelecimentos')
}

// Descobre qual estabelecimento é o dono da sessão; o JWT só carrega o email
export function buscarMeuEstabelecimento() {
  return requisitar('/api/estabelecimentos/me')
}

// Conta do estabelecimento: dados do local (email e foto não mudam por aqui) e senha
export function atualizarDadosEstabelecimento({ nome, categoria, endereco, telefone }) {
  return requisitar('/api/estabelecimentos/me', {
    metodo: 'PUT',
    corpo: { nome, categoria, endereco, telefone }
  })
}

export function alterarSenhaEstabelecimento(senhaAtual, novaSenha) {
  return requisitar('/api/estabelecimentos/me/senha', { metodo: 'PUT', corpo: { senhaAtual, novaSenha } })
}

// --- postagens ---

export function buscarPostagensDoEstabelecimento(estabelecimentoId) {
  return requisitar(`/api/postagens/postagens?estabelecimentoId=${estabelecimentoId}`)
}

// O backend pega o estabelecimento dono do token, então não mandamos o id aqui
export function criarPostagem(postagem) {
  return requisitar('/api/postagens/postagem', { metodo: 'POST', corpo: postagem })
}

export function atualizarPostagem(postagem) {
  return requisitar('/api/postagens/atualiza/postagem', { metodo: 'PUT', corpo: postagem })
}

// Cria uma cópia da postagem (com foto) na data informada; devolve a postagem nova
export function duplicarPostagem(id, data) {
  return requisitar(`/api/postagens/${id}/duplicar`, { metodo: 'POST', corpo: { data } })
}

export function excluirPostagem(id) {
  return requisitar(`/api/postagens/${id}`, { metodo: 'DELETE' })
}

// Devolvem a postagem já com o novo estado de "ativa"
export function ativarPostagem(id) {
  return requisitar(`/api/postagens/${id}/ativar`, { metodo: 'PATCH' })
}

export function desativarPostagem(id) {
  return requisitar(`/api/postagens/${id}/desativar`, { metodo: 'PATCH' })
}

export function enviarFotoPostagem(id, arquivo) {
  const corpo = new FormData()
  corpo.append('foto', arquivo)
  return requisitar(`/api/postagens/${id}/foto`, { metodo: 'POST', corpo })
}

export function removerFotoPostagem(id) {
  return requisitar(`/api/postagens/${id}/foto`, { metodo: 'DELETE' })
}

// A foto do estabelecimento é sempre a do dono da sessão, então não leva id
export function enviarFotoEstabelecimento(arquivo) {
  const corpo = new FormData()
  corpo.append('foto', arquivo)
  return requisitar('/api/estabelecimentos/me/foto', { metodo: 'POST', corpo })
}

export function removerFotoEstabelecimento() {
  return requisitar('/api/estabelecimentos/me/foto', { metodo: 'DELETE' })
}

// Feed do cliente: só postagens ativas; filtros vazios são ignorados
export function buscarPostagens({ texto, estabelecimentoId, tipo, de, ate, precoMax } = {}) {
  const params = new URLSearchParams()
  if (texto?.trim()) params.set('texto', texto.trim())
  if (estabelecimentoId) params.set('estabelecimentoId', estabelecimentoId)
  if (tipo) params.set('tipo', tipo)
  if (de) params.set('de', de)
  if (ate) params.set('ate', ate)
  if (precoMax !== undefined && precoMax !== null) params.set('precoMax', precoMax)
  const consulta = params.toString()
  return requisitar(`/api/postagens/busca${consulta ? `?${consulta}` : ''}`)
}

export function buscarTiposPostagem() {
  return requisitar('/api/postagens/tipos')
}
