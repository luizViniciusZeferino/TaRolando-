import { useCallback, useEffect, useState } from 'react'
import { useAuth } from '../../auth/AuthContext'
import { sessaoInvalida } from '../../api/http'
import {
  buscarMeuEstabelecimento,
  buscarPostagensDoEstabelecimento,
  criarPostagem,
  atualizarPostagem,
  duplicarPostagem,
  excluirPostagem,
  ativarPostagem,
  desativarPostagem,
  enviarFotoPostagem,
  removerFotoPostagem
} from '../../api/tarolando'
import FormPostagem from './FormPostagem'
import FotoEstabelecimento from './FotoEstabelecimento'
import Foto from '../../components/Foto'
import BotaoTema from '../../components/BotaoTema'
import LinkConta from '../../components/LinkConta'
import Icone from '../../components/Icone'
import { statusPostagem } from '../../utils/status'
import { formatarData, formatarHora, formatarPreco } from '../../utils/formatar'

export default function Painel() {
  const { sair } = useAuth()

  const [estabelecimento, setEstabelecimento] = useState(null)
  const [postagens, setPostagens] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')

  // null = formulário fechado; 'nova' = criando; objeto = editando aquela postagem
  const [emEdicao, setEmEdicao] = useState(null)
  const [salvando, setSalvando] = useState(false)
  // id da postagem cujo ativar/desativar está em andamento, para travar o botão dela
  const [alternandoId, setAlternandoId] = useState(null)
  // Postagem com o seletor de data da duplicação aberto: { id, data } ou null
  const [duplicando, setDuplicando] = useState(null)
  const [enviandoDuplicata, setEnviandoDuplicata] = useState(false)

  const tratarErro = useCallback(
    (e) => {
      if (sessaoInvalida(e.status)) {
        sair()
        return
      }
      setErro(e.message)
    },
    [sair]
  )

  useEffect(() => {
    let ativo = true

    async function carregar() {
      try {
        const meu = await buscarMeuEstabelecimento()
        const lista = await buscarPostagensDoEstabelecimento(meu.id)
        if (!ativo) return
        setEstabelecimento(meu)
        setPostagens(lista ?? [])
      } catch (e) {
        if (ativo) tratarErro(e)
      } finally {
        if (ativo) setCarregando(false)
      }
    }

    carregar()
    return () => {
      ativo = false
    }
  }, [tratarErro])

  async function recarregarPostagens() {
    const lista = await buscarPostagensDoEstabelecimento(estabelecimento.id)
    setPostagens(lista ?? [])
  }

  async function salvar(dados, { foto, removerFoto }) {
    setErro('')
    setSalvando(true)
    let salva
    try {
      salva = dados.id ? await atualizarPostagem(dados) : await criarPostagem(dados)
    } catch (e) {
      tratarErro(e)
      setSalvando(false)
      return
    }

    // A postagem já existe neste ponto: se só a foto falhar, fecha o formulário mesmo assim,
    // senão um novo "Salvar" de uma postagem nova criaria uma duplicada
    try {
      if (foto) {
        await enviarFotoPostagem(salva.id, foto)
      } else if (removerFoto && salva.fotoUrl) {
        await removerFotoPostagem(salva.id)
      }
    } catch (e) {
      if (sessaoInvalida(e.status)) {
        sair()
        return
      }
      setErro(`A postagem foi salva, mas a foto não: ${e.message}`)
    }

    try {
      await recarregarPostagens()
    } catch (e) {
      tratarErro(e)
    }
    setEmEdicao(null)
    setSalvando(false)
  }

  async function alternarAtivacao(postagem) {
    setErro('')
    setAlternandoId(postagem.id)
    try {
      const atualizada = postagem.ativa
        ? await desativarPostagem(postagem.id)
        : await ativarPostagem(postagem.id)
      // O backend devolve a postagem atualizada, então dá para trocar só ela sem recarregar a lista
      setPostagens((lista) => lista.map((p) => (p.id === atualizada.id ? atualizada : p)))
    } catch (e) {
      tratarErro(e)
    } finally {
      setAlternandoId(null)
    }
  }

  async function confirmarDuplicacao(evento) {
    evento.preventDefault()
    setErro('')
    setEnviandoDuplicata(true)
    try {
      await duplicarPostagem(duplicando.id, duplicando.data)
      await recarregarPostagens()
      setDuplicando(null)
    } catch (e) {
      tratarErro(e)
    } finally {
      setEnviandoDuplicata(false)
    }
  }

  async function excluir(postagem) {
    if (!window.confirm(`Excluir a postagem "${postagem.titulo}"?`)) return

    setErro('')
    try {
      await excluirPostagem(postagem.id)
      await recarregarPostagens()
    } catch (e) {
      tratarErro(e)
    }
  }

  return (
    <div className="pagina">
      <header className="topo">
        <div>
          <h1 className="marca marca-pequena">Tá<span>Rolando</span></h1>
          {estabelecimento && <p className="nome-estabelecimento">{estabelecimento.nome}</p>}
        </div>
        <div className="acoes-topo">
          {estabelecimento && !emEdicao && (
            <button type="button" className="botao-compacto botao-principal" onClick={() => setEmEdicao('nova')}>
              <Icone nome="mais" />
              Nova postagem
            </button>
          )}
          <BotaoTema />
          <LinkConta to="/estabelecimento/conta" />
          <button type="button" className="botao-secundario" onClick={sair}>
            Sair
          </button>
        </div>
      </header>

      <main>
        {estabelecimento && (
          <FotoEstabelecimento
            estabelecimento={estabelecimento}
            onAtualizado={setEstabelecimento}
            onErro={(e) => (e ? tratarErro(e) : setErro(''))}
          />
        )}

        <div className="cabecalho-secao">
          <h2>Minhas postagens</h2>
          {postagens.length > 0 && <span className="discreto contagem">{postagens.length}</span>}
        </div>

        {erro && <p className="alerta">{erro}</p>}

        {emEdicao && (
          <FormPostagem
            // Remonta o formulário ao trocar de postagem, senão os campos ficam com os valores antigos
            key={emEdicao === 'nova' ? 'nova' : emEdicao.id}
            postagem={emEdicao === 'nova' ? null : emEdicao}
            nomeEstabelecimento={estabelecimento?.nome}
            onSalvar={salvar}
            onCancelar={() => setEmEdicao(null)}
            salvando={salvando}
          />
        )}

        {carregando && <p className="aviso">Carregando...</p>}
        {!carregando && !erro && postagens.length === 0 && (
          <p className="aviso">Você ainda não publicou nada. Crie sua primeira postagem.</p>
        )}

        <ul className="lista-postagens">
          {postagens.map((p) => {
            const status = statusPostagem(p)
            const preco = formatarPreco(p.preco)
            return (
            <li key={p.id} className={p.ativa ? 'cartao-postagem' : 'cartao-postagem postagem-inativa'}>
              {p.fotoUrl && <Foto className="foto-postagem" src={p.fotoUrl} alt={p.titulo} />}
              <div className="info-postagem">
                <div className="cabecalho-postagem">
                  <span className={`status status-${status.chave}`} title={status.dica}>
                    {status.rotulo}
                  </span>
                  {p.tipo && <span className="etiqueta">{p.tipo}</span>}
                </div>
                <h3>{p.titulo}</h3>
                <p className="meta-postagem">
                  <Icone nome="calendario" tamanho={14} />
                  {formatarData(p.data)}
                  <Icone nome="relogio" tamanho={14} />
                  {formatarHora(p.horaInicio)} às {formatarHora(p.horaFim)}
                  {preco && <span className={Number(p.preco) === 0 ? 'preco preco-gratis' : 'preco'}>{preco}</span>}
                </p>
                {status.chave === 'encerrada' && <p className="dica-status">{status.dica}</p>}
                {p.descricao && <p className="descricao-postagem">{p.descricao}</p>}

                <div className="acoes-postagem">
                  <button type="button" className="botao-secundario" onClick={() => setEmEdicao(p)}>
                    <Icone nome="editar" tamanho={14} />
                    Editar
                  </button>
                  <button
                    type="button"
                    className="botao-secundario"
                    onClick={() => setDuplicando({ id: p.id, data: '' })}
                    disabled={duplicando?.id === p.id}
                    title="Criar uma cópia desta postagem em outra data"
                  >
                    <Icone nome="duplicar" tamanho={14} />
                    Duplicar
                  </button>
                  <button
                    type="button"
                    className="botao-secundario"
                    onClick={() => alternarAtivacao(p)}
                    disabled={alternandoId === p.id}
                    title={p.ativa ? 'Esconder dos clientes sem excluir' : 'Voltar a mostrar para os clientes'}
                  >
                    <Icone nome={p.ativa ? 'pausar' : 'ativar'} tamanho={14} />
                    {p.ativa ? 'Desativar' : 'Ativar'}
                  </button>
                  <button type="button" className="botao-secundario botao-perigo" onClick={() => excluir(p)}>
                    <Icone nome="excluir" tamanho={14} />
                    Excluir
                  </button>
                </div>
              </div>

              {duplicando?.id === p.id && (
                <form className="form-duplicar" onSubmit={confirmarDuplicacao}>
                  <label>
                    Nova data
                    <input
                      type="date"
                      value={duplicando.data}
                      onChange={(e) => setDuplicando({ id: p.id, data: e.target.value })}
                      required
                      autoFocus
                    />
                  </label>
                  <button type="submit" className="botao-compacto" disabled={enviandoDuplicata}>
                    {enviandoDuplicata ? 'Duplicando...' : 'Duplicar'}
                  </button>
                  <button
                    type="button"
                    className="botao-secundario"
                    onClick={() => setDuplicando(null)}
                    disabled={enviandoDuplicata}
                  >
                    Cancelar
                  </button>
                </form>
              )}
            </li>
            )
          })}
        </ul>
      </main>
    </div>
  )
}
