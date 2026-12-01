import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { buscarEstabelecimentos, buscarPostagens, buscarTiposPostagem } from '../api/tarolando'
import { sessaoInvalida } from '../api/http'
import BarraPesquisa from '../components/BarraPesquisa'
import CampoBusca from '../components/CampoBusca'
import BotaoTema from '../components/BotaoTema'
import Foto from '../components/Foto'
import { formatarData, formatarHora, formatarPreco } from '../utils/formatar'

const SEM_FILTROS = { texto: '', estabelecimento: null, tipo: null, data: null, preco: null }

// Espera o usuário parar de digitar antes de buscar, para não disparar uma requisição por tecla
function useAtrasado(valor, ms) {
  const [atrasado, setAtrasado] = useState(valor)
  useEffect(() => {
    const t = setTimeout(() => setAtrasado(valor), ms)
    return () => clearTimeout(t)
  }, [valor, ms])
  return atrasado
}

export default function Home() {
  const { sair } = useAuth()
  const [estabelecimentos, setEstabelecimentos] = useState([])
  const [tipos, setTipos] = useState([])
  const [carregandoLugares, setCarregandoLugares] = useState(true)

  const [filtros, setFiltros] = useState(SEM_FILTROS)
  const textoAtrasado = useAtrasado(filtros.texto, 300)
  const [postagens, setPostagens] = useState([])
  const [carregandoPostagens, setCarregandoPostagens] = useState(true)
  const [erro, setErro] = useState('')

  useEffect(() => {
    let ativo = true

    Promise.all([buscarEstabelecimentos(), buscarTiposPostagem()])
      .then(([lugares, listaTipos]) => {
        if (!ativo) return
        setEstabelecimentos(lugares ?? [])
        setTipos(listaTipos ?? [])
      })
      .catch((e) => {
        if (!ativo) return
        // O http.js já apagou o token; aqui é só sincronizar o estado
        // para a rota protegida mandar de volta ao login
        if (sessaoInvalida(e.status)) {
          sair()
          return
        }
        setErro(e.message)
      })
      .finally(() => {
        if (ativo) setCarregandoLugares(false)
      })

    return () => {
      ativo = false
    }
  }, [sair])

  // Refaz a busca a cada mudança de filtro. O `ativo` descarta respostas de buscas
  // antigas que cheguem depois da mais nova (ex.: digitação rápida).
  const { estabelecimento, tipo, data, preco } = filtros
  useEffect(() => {
    let ativo = true
    setCarregandoPostagens(true)

    buscarPostagens({
      texto: textoAtrasado,
      estabelecimentoId: estabelecimento?.id,
      tipo,
      de: data?.de,
      ate: data?.ate,
      precoMax: preco?.max
    })
      .then((lista) => {
        if (!ativo) return
        setPostagens(lista ?? [])
        setErro('')
      })
      .catch((e) => {
        if (!ativo) return
        if (sessaoInvalida(e.status)) {
          sair()
          return
        }
        setErro(e.message)
      })
      .finally(() => {
        if (ativo) setCarregandoPostagens(false)
      })

    return () => {
      ativo = false
    }
  }, [textoAtrasado, estabelecimento, tipo, data, preco, sair])

  const temFiltro =
    filtros.texto.trim() !== '' || filtros.estabelecimento || filtros.tipo || filtros.data || filtros.preco

  return (
    <div className="pagina">
      <header className="topo">
        <h1 className="marca marca-pequena">Tá<span>Rolando</span></h1>
        <div className="acoes-topo">
          <CampoBusca valor={filtros.texto} onChange={(texto) => setFiltros((f) => ({ ...f, texto }))} />
          <BotaoTema />
          <Link to="/conta" className="botao-secundario botao-icone" aria-label="Configurações da conta" title="Configurações da conta">
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              <circle cx="12" cy="12" r="3" />
              <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z" />
            </svg>
          </Link>
          <button type="button" className="botao-secundario" onClick={sair}>
            Sair
          </button>
        </div>
      </header>

      <main>
        <div className="cabecalho-secao">
          <h2>O que tá rolando</h2>
          {temFiltro && (
            <button type="button" className="botao-link" onClick={() => setFiltros(SEM_FILTROS)}>
              Limpar filtros
            </button>
          )}
        </div>

        <BarraPesquisa filtros={filtros} onChange={setFiltros} estabelecimentos={estabelecimentos} tipos={tipos} />

        {erro && <p className="alerta">{erro}</p>}

        {/* aria-live avisa leitores de tela quando o resultado muda */}
        <p className="aviso resumo-busca" aria-live="polite">
          {carregandoPostagens
            ? 'Buscando...'
            : postagens.length === 0
              ? temFiltro
                ? 'Nada encontrado com esses filtros.'
                : 'Nenhuma postagem por enquanto. Volte mais tarde!'
              : `${postagens.length} ${postagens.length === 1 ? 'postagem' : 'postagens'}`}
        </p>

        <ul className={carregandoPostagens ? 'feed feed-carregando' : 'feed'}>
          {postagens.map((p) => (
            <li key={p.id} className="cartao-feed">
              <Foto src={p.fotoUrl} alt={p.titulo} loading="lazy" />
              <div className="corpo-feed">
                <div className="cabecalho-postagem">
                  {p.tipo && <span className="etiqueta">{p.tipo}</span>}
                  {formatarPreco(p.preco) && (
                    <span className={Number(p.preco) === 0 ? 'preco preco-gratis' : 'preco'}>
                      {formatarPreco(p.preco)}
                    </span>
                  )}
                </div>
                <h3>{p.titulo}</h3>
                <p className="local-feed">{p.estabelecimento?.nome}</p>
                <p className="discreto">
                  {formatarData(p.data)} · {formatarHora(p.horaInicio)} às {formatarHora(p.horaFim)}
                </p>
                {p.descricao && <p className="descricao-feed">{p.descricao}</p>}
              </div>
            </li>
          ))}
        </ul>

        <h2>Estabelecimentos</h2>

        {carregandoLugares && <p className="aviso">Carregando...</p>}
        {!carregandoLugares && !erro && estabelecimentos.length === 0 && (
          <p className="aviso">Nenhum estabelecimento cadastrado ainda.</p>
        )}

        <ul className="grade">
          {estabelecimentos.map((e) => (
            <li key={e.id} className="cartao-lugar">
              <Foto src={e.fotoUrl} alt={e.nome} />
              <div className="corpo-lugar">
                <h3>{e.nome}</h3>
                {e.categoria && <span className="etiqueta">{e.categoria}</span>}
                {e.endereco && <p>{e.endereco}</p>}
                {e.telefone && <p className="discreto">{e.telefone}</p>}
              </div>
            </li>
          ))}
        </ul>
      </main>
    </div>
  )
}
