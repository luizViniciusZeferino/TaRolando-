import { useEffect, useState } from 'react'
import Foto from '../../components/Foto'
import CartaoFeed from '../../components/CartaoFeed'
import { TIPOS_FOTO, validarFoto } from '../../utils/foto'

// Mesmo limite do backend (PostagemRequest)
const LIMITE_DESCRICAO = 2000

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
export default function FormPostagem({ postagem, nomeEstabelecimento, onSalvar, onCancelar, salvando }) {
  const [form, setForm] = useState(() => valoresIniciais(postagem))
  const [erro, setErro] = useState('')

  const [novaFoto, setNovaFoto] = useState(null)
  const [previaNovaFoto, setPreviaNovaFoto] = useState(null)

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

  // A foto é obrigatória: na edição dá para trocar, mas não para ficar sem
  const fotoExibida = previaNovaFoto ?? postagem?.fotoUrl

  function escolherFoto(evento) {
    const arquivo = evento.target.files[0]
    // Limpa o input para que escolher o mesmo arquivo de novo ainda dispare o onChange
    evento.target.value = ''
    if (!arquivo) return

    const problema = validarFoto(arquivo)
    if (problema) {
      setErro(problema)
      return
    }
    setErro('')
    setNovaFoto(arquivo)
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
    // O "required" do navegador aceita só espaços; aqui não
    if (!form.descricao.trim()) {
      setErro('Escreva uma descrição para a postagem.')
      return
    }
    // A foto vai num endpoint próprio depois de salvar, então quem garante que ela existe é o formulário
    if (!fotoExibida) {
      setErro('Escolha uma foto para a postagem.')
      return
    }

    setErro('')
    // No PUT o id é obrigatório; no POST ele nem vai no corpo. Preço "0" = gratuito
    const corpo = { ...form, descricao: form.descricao.trim(), preco: Number(form.preco) }
    const dados = postagem ? { ...corpo, id: postagem.id } : corpo
    onSalvar(dados, { foto: novaFoto })
  }

  // O que o cliente verá no feed, montado a partir do que está digitado agora
  const previa = {
    ...form,
    titulo: form.titulo.trim() || 'Título da postagem',
    preco: form.preco === '' ? null : Number(form.preco),
    fotoUrl: fotoExibida
  }

  return (
    <form className="cartao-form form-postagem" onSubmit={aoEnviar}>
      <h3>{postagem ? 'Editar postagem' : 'Nova postagem'}</h3>

      {erro && <p className="alerta">{erro}</p>}

      <div className="form-postagem-colunas">
        <div className="form-postagem-campos">
          <fieldset className="grupo-form">
            <legend>Detalhes</legend>

            <div className="linha">
              <label className="campo-largo">
                Título
                <input value={form.titulo} onChange={alterar('titulo')} maxLength={120} required />
              </label>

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
            </div>

            <label>
              Descrição
              <textarea
                value={form.descricao}
                onChange={alterar('descricao')}
                maxLength={LIMITE_DESCRICAO}
                rows={5}
                placeholder="Conte o que vai rolar: atrações, preços, regras de entrada..."
                required
              />
              <span className="contador">
                {form.descricao.length}/{LIMITE_DESCRICAO}
              </span>
            </label>
          </fieldset>

          <fieldset className="grupo-form">
            <legend>Data, horário e preço</legend>

            <div className="linha">
              <label>
                Data
                <input type="date" value={form.data} onChange={alterar('data')} required />
              </label>

              <label>
                Início
                <input type="time" value={form.horaInicio} onChange={alterar('horaInicio')} required />
              </label>

              <label>
                Término
                <input type="time" value={form.horaFim} onChange={alterar('horaFim')} required />
              </label>
            </div>

            <label className="campo-preco">
              Preço (R$)
              <input
                type="number"
                min="0"
                step="0.01"
                inputMode="decimal"
                value={form.preco}
                onChange={alterar('preco')}
                placeholder="0 = gratuito"
                required
              />
            </label>
            <p className="discreto dica-campo">Use 0 para eventos gratuitos.</p>
          </fieldset>

          <fieldset className="grupo-form">
            <legend>Foto</legend>

            <div className="campo-foto">
              <Foto className="previa-foto" src={fotoExibida} alt="Prévia da foto da postagem" />
              <div className="acoes-foto">
                <label className="botao-secundario botao-arquivo">
                  {fotoExibida ? 'Trocar foto' : 'Escolher foto'}
                  <input type="file" accept={TIPOS_FOTO.join(',')} onChange={escolherFoto} />
                </label>
              </div>
              <span className="discreto">Obrigatória. JPG, PNG ou WEBP, até 5 MB.</span>
            </div>
          </fieldset>
        </div>

        <aside className="previa-postagem" aria-label="Prévia de como o cliente verá a postagem">
          <span className="rotulo-previa">Como o cliente vê</span>
          <CartaoFeed postagem={previa} nomeEstabelecimento={nomeEstabelecimento} />
        </aside>
      </div>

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
