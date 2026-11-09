import { useState } from 'react'
import Foto from '../../components/Foto'
import { enviarFotoEstabelecimento, removerFotoEstabelecimento } from '../../api/tarolando'
import { TIPOS_FOTO, validarFoto } from '../../utils/foto'

// Diferente da foto da postagem, aqui não há formulário com "Salvar":
// escolher ou remover a foto já manda para o backend na hora.
export default function FotoEstabelecimento({ estabelecimento, onAtualizado, onErro }) {
  const [enviando, setEnviando] = useState(false)

  async function executar(acao) {
    onErro(null)
    setEnviando(true)
    try {
      onAtualizado(await acao())
    } catch (e) {
      onErro(e)
    } finally {
      setEnviando(false)
    }
  }

  function escolherFoto(evento) {
    const arquivo = evento.target.files[0]
    // Limpa o input para que escolher o mesmo arquivo de novo ainda dispare o onChange
    evento.target.value = ''
    if (!arquivo) return

    const problema = validarFoto(arquivo)
    if (problema) {
      onErro(new Error(problema))
      return
    }
    executar(() => enviarFotoEstabelecimento(arquivo))
  }

  function tirarFoto() {
    if (!window.confirm('Remover a foto do estabelecimento?')) return
    executar(() => removerFotoEstabelecimento())
  }

  const temFoto = Boolean(estabelecimento.fotoUrl)

  return (
    <section className="foto-estabelecimento">
      <Foto className="previa-foto-estabelecimento" src={estabelecimento.fotoUrl} alt={estabelecimento.nome} />
      <div>
        <h2>Foto do estabelecimento</h2>
        <p className="discreto">Aparece para os clientes na lista de estabelecimentos. JPG, PNG ou WEBP, até 5 MB.</p>
        <div className="acoes-foto">
          <label className={enviando ? 'botao-secundario botao-arquivo desabilitado' : 'botao-secundario botao-arquivo'}>
            {enviando ? 'Enviando...' : temFoto ? 'Trocar foto' : 'Escolher foto'}
            <input type="file" accept={TIPOS_FOTO.join(',')} onChange={escolherFoto} disabled={enviando} />
          </label>
          {temFoto && (
            <button type="button" className="botao-secundario botao-perigo" onClick={tirarFoto} disabled={enviando}>
              Remover foto
            </button>
          )}
        </div>
      </div>
    </section>
  )
}
