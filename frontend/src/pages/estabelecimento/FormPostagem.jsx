import { useState } from 'react'

// O backend devolve hora como HH:mm:ss; o <input type="time"> quer HH:mm
function paraCampoHora(hora) {
  return hora ? hora.slice(0, 5) : ''
}

function valoresIniciais(postagem) {
  if (!postagem) {
    return { titulo: '', descricao: '', tipo: '', data: '', horaInicio: '', horaFim: '' }
  }
  return {
    titulo: postagem.titulo ?? '',
    descricao: postagem.descricao ?? '',
    tipo: postagem.tipo ?? '',
    data: postagem.data ?? '',
    horaInicio: paraCampoHora(postagem.horaInicio),
    horaFim: paraCampoHora(postagem.horaFim)
  }
}

// Serve para criar e para editar: a diferença é só o `postagem` recebido.
export default function FormPostagem({ postagem, onSalvar, onCancelar, salvando }) {
  const [form, setForm] = useState(() => valoresIniciais(postagem))
  const [erro, setErro] = useState('')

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
    // No PUT o id é obrigatório; no POST ele nem vai no corpo
    onSalvar(postagem ? { ...form, id: postagem.id } : form)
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
        <input value={form.descricao} onChange={alterar('descricao')} placeholder="Entrada gratuita até as 20h" />
      </label>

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
