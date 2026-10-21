// Wrapper de fetch: monta o header de autenticação, interpreta o corpo de erro
// do ApiExceptionHandler e transforma qualquer falha numa Error com mensagem legível.

const CHAVE_TOKEN = 'tarolando.token'
const CHAVE_PAPEL = 'tarolando.papel'

export const CLIENTE = 'CLIENTE'
export const ESTABELECIMENTO = 'ESTABELECIMENTO'

export function lerToken() {
  return localStorage.getItem(CHAVE_TOKEN)
}

// O papel é guardado no login em vez de decodificado do JWT: já sabemos qual é,
// porque sabemos qual endpoint de login foi chamado.
export function lerPapel() {
  return localStorage.getItem(CHAVE_PAPEL)
}

export function salvarSessao(token, papel) {
  localStorage.setItem(CHAVE_TOKEN, token)
  localStorage.setItem(CHAVE_PAPEL, papel)
}

export function apagarToken() {
  localStorage.removeItem(CHAVE_TOKEN)
  localStorage.removeItem(CHAVE_PAPEL)
}

export class ErroHttp extends Error {
  constructor(mensagem, status, campos) {
    super(mensagem)
    this.status = status
    this.campos = campos
  }
}

export async function requisitar(caminho, { metodo = 'GET', corpo, autenticado = true } = {}) {
  const headers = {}
  // FormData (upload) vai sem Content-Type: o navegador monta o multipart com o boundary
  const ehFormData = corpo instanceof FormData
  if (corpo !== undefined && !ehFormData) headers['Content-Type'] = 'application/json'

  if (autenticado) {
    const token = lerToken()
    if (token) headers['Authorization'] = `Bearer ${token}`
  }

  let resposta
  try {
    resposta = await fetch(caminho, {
      method: metodo,
      headers,
      body: corpo === undefined || ehFormData ? corpo : JSON.stringify(corpo)
    })
  } catch {
    throw new ErroHttp('Não foi possível falar com o servidor. Ele está rodando?', 0)
  }

  // 204 e afins não têm corpo
  const texto = await resposta.text()
  const dados = texto ? seguroJson(texto) : null

  if (!resposta.ok) {
    // Sessão caiu: derruba o token para a rota protegida redirecionar ao login
    if (autenticado && sessaoInvalida(resposta.status)) apagarToken()
    throw new ErroHttp(
      dados?.mensagem || mensagemPadrao(resposta.status),
      resposta.status,
      dados?.campos
    )
  }

  return dados
}

function seguroJson(texto) {
  try {
    return JSON.parse(texto)
  } catch {
    return null
  }
}

// Com token expirado ou inválido o JwtAuthenticationFilter simplesmente não
// autentica, e aí o Spring responde 403 em vez de 401. Numa chamada autenticada
// os dois status querem dizer a mesma coisa: a sessão não vale mais.
export function sessaoInvalida(status) {
  return status === 401 || status === 403
}

function mensagemPadrao(status) {
  if (sessaoInvalida(status)) return 'Sessão expirada. Entre novamente.'
  if (status === 404) return 'Não encontrado.'
  if (status === 409) return 'Este email já está cadastrado.'
  return `Erro inesperado no servidor (${status}).`
}
