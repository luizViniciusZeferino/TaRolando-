import { useEffect, useState } from 'react'

// Mesmos limites do backend (PostagemRequest e FotoPostagemStorage)
const LIMITE_DESCRICAO = 2000
const TIPOS_FOTO = ['image/jpeg', 'image/png', 'image/webp']
const TAMANHO_MAXIMO_FOTO = 5 * 1024 * 1024

// O backend devolve hora como HH:mm:ss; o <input type="time"> quer HH:mm
function paraCampoHora(hora) {
  return hora ? hora.slice(0, 5) : ''
}

function valoresIniciais(postagem) {
  if (!postagem) {
    return { titulo: '', descricao: '', tipo: '', data: '', horaInicio: '', horaFim: '', preco: '' }
  }
  return {
    titulo: postagem.titulo ?? '',
    descricao: postagem.descricao ?? '',
    tipo: postagem.tipo ?? '',
    data: postagem.data ?? '',
    horaInicio: paraCampoHora(postagem.horaInicio),
    horaFim: paraCampoHora(postagem.horaFim),
    preco: postagem.preco ?? ''
  }
}

// Serve para criar e para editar: a diferença é só o `postagem` recebido.
export default function FormPostagem({ postagem, onSalvar, onCancelar, salvando }) {
  const [form, setForm] = useState(() => valoresIniciais(postagem))
  const [erro, setErro] = useState('')

  const [novaFoto, setNovaFoto] = useState(null)
  const [previaNovaFoto, setPreviaNovaFoto] = useState(null)
  const [removerFotoAtual, setRemoverFotoAtual] = useState(false)

  // Libera a URL temporária da prévia ao trocar de arquivo ou fechar o formulário
  useEffect(() => {
    if (!novaFoto) {
      setPreviaNovaFoto(null)
      return
    }
    const url = URL.createObjectURL(novaFoto)
    setPreviaNovaFoto(url)
    return () => URL.revokeObjectURL(url)
  }, [novaFoto])

  const fotoAtual = removerFotoAtual ? null : postagem?.fotoUrl
  const fotoExibida = previaNovaFoto ?? fotoAtual

  function escolherFoto(evento) {
    const arquivo = evento.target.files[0]
    // Limpa o input para que escolher o mesmo arquivo de novo ainda dispare o onChange
    evento.target.value = ''
    if (!arquivo) return

    if (!TIPOS_FOTO.includes(arquivo.type)) {
      setErro('A foto precisa ser JPG, PNG ou WEBP.')
      return
    }
    if (arquivo.size > TAMANHO_MAXIMO_FOTO) {
      setErro('A foto deve ter no máximo 5 MB.')
      return
    }
    setErro('')
    setNovaFoto(arquivo)
  }

  function tirarFoto() {
    setNovaFoto(null)
    setRemoverFotoAtual(true)
  }

  function alterar(campo) {
    return (evento) => setForm((atual) => ({ ...atual, [campo]: evento.target.value }))
  }

  function aoEnviar(evento) {
    evento.preventDefault()

    if (form.horaFim <= form.horaInicio) {
      setErro('A hora de término deve ser depois da hora de início.')
      return
    }

    setErro('')
    // No PUT o id é obrigatório; no POST ele nem vai no corpo.
    // A foto vai à parte porque o backend recebe ela num endpoint multipart próprio.
    // Campo de preço vazio = não informado (null); "0" = gratuito
    const corpo = { ...form, preco: form.preco === '' ? null : Number(form.preco) }
    const dados = postagem ? { ...corpo, id: postagem.id } : corpo
    onSalvar(dados, { foto: novaFoto, removerFoto: removerFotoAtual && !novaFoto })
  }

  return (
    <form className="cartao-form" onSubmit={aoEnviar}>
      <h3>{postagem ? 'Editar postagem' : 'Nova postagem'}</h3>

      {erro && <p className="alerta">{erro}</p>}

      <label>
        Título
        <input value={form.titulo} onChange={alterar('titulo')} maxLength={120} required />
      </label>

      <label>
        Descrição
        <textarea
          value={form.descricao}
          onChange={alterar('descricao')}
          maxLength={LIMITE_DESCRICAO}
          rows={5}
          placeholder="Conte o que vai rolar: atrações, preços, regras de entrada..."
        />
        <span className="contador">
          {form.descricao.length}/{LIMITE_DESCRICAO}
        </span>
      </label>

      <div className="campo-foto">
        <span className="rotulo">Foto</span>
        {fotoExibida ? (
          <img className="previa-foto" src={fotoExibida} alt="Prévia da foto da postagem" />
        ) : (
          <div className="previa-foto foto-vazia">sem foto</div>
        )}
        <div className="acoes-foto">
          <label className="botao-secundario botao-arquivo">
            {fotoExibida ? 'Trocar foto' : 'Escolher foto'}
            <input type="file" accept={TIPOS_FOTO.join(',')} onChange={escolherFoto} />
          </label>
          {fotoExibida && (
            <button type="button" className="botao-secundario botao-perigo" onClick={tirarFoto}>
              Remover foto
            </button>
          )}
        </div>
        <span className="discreto">JPG, PNG ou WEBP, até 5 MB.</span>
      </div>

      <div className="linha">
        <label>
          Tipo
          <input
            value={form.tipo}
            onChange={alterar('tipo')}
            maxLength={60}
            placeholder="evento, promoção..."
            required
          />
        </label>

        <label>
          Data
          <input type="date" value={form.data} onChange={alterar('data')} required />
        </label>
      </div>

      <div className="linha">
        <label>
          Início
          <input type="time" value={form.horaInicio} onChange={alterar('horaInicio')} required />
        </label>

        <label>
          Término
          <input type="time" value={form.horaFim} onChange={alterar('horaFim')} required />
        </label>

        <label>
          Preço (R$)
          <input
            type="number"
            min="0"
            step="0.01"
            inputMode="decimal"
            value={form.preco}
            onChange={alterar('preco')}
            placeholder="0 = gratuito"
          />
        </label>
      </div>
      <p className="discreto dica-campo">Deixe o preço vazio se não quiser informar.</p>

      <div className="acoes-form">
        <button type="submit" disabled={salvando}>
          {salvando ? 'Salvando...' : 'Salvar'}
        </button>
        <button type="button" className="botao-secundario" onClick={onCancelar} disabled={salvando}>
          Cancelar
        </button>
      </div>
    </form>
  )
}
