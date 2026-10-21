import { useEffect, useRef, useState } from 'react'
import { paraDataIso } from '../utils/formatar'

// Atalhos do ticket "Data". Calculados na hora do clique, para "hoje" ser sempre hoje.
function opcoesDeData() {
  const hoje = new Date()
  const somarDias = (n) => {
    const d = new Date(hoje)
    d.setDate(d.getDate() + n)
    return d
  }

  // Fim de semana = sexta a domingo; no sábado ou domingo, vai de hoje até domingo
  const diaSemana = hoje.getDay() // 0 = domingo
  const ateDomingo = diaSemana === 0 ? 0 : 7 - diaSemana
  const ateSexta = diaSemana >= 5 || diaSemana === 0 ? 0 : 5 - diaSemana

  return [
    { chave: 'hoje', rotulo: 'Hoje', de: paraDataIso(hoje), ate: paraDataIso(hoje) },
    { chave: 'amanha', rotulo: 'Amanhã', de: paraDataIso(somarDias(1)), ate: paraDataIso(somarDias(1)) },
    {
      chave: 'fds',
      rotulo: 'Este fim de semana',
      de: paraDataIso(somarDias(ateSexta)),
      ate: paraDataIso(somarDias(ateDomingo))
    },
    { chave: '7dias', rotulo: 'Próximos 7 dias', de: paraDataIso(hoje), ate: paraDataIso(somarDias(6)) }
  ]
}

const OPCOES_PRECO = [
  { max: 0, rotulo: 'Gratuito' },
  { max: 20, rotulo: 'Até R$ 20' },
  { max: 50, rotulo: 'Até R$ 50' },
  { max: 100, rotulo: 'Até R$ 100' }
]

function rotuloIntervalo(de, ate) {
  const curta = (iso) => (iso ? iso.split('-').reverse().slice(0, 2).join('/') : '')
  if (de && ate) return de === ate ? curta(de) : `${curta(de)} a ${curta(ate)}`
  return de ? `A partir de ${curta(de)}` : `Até ${curta(ate)}`
}

/**
 * Campo de texto livre e, à direita, os "tickets" de filtro. Cada ticket abre um
 * painel de opções; com um filtro escolhido ele fica destacado e ganha um "×" para limpar.
 *
 * `filtros` = { texto, estabelecimento: {id, nome}, tipo, data: {de, ate, rotulo}, preco: {max, rotulo} }
 */
export default function BarraPesquisa({ filtros, onChange, estabelecimentos, tipos }) {
  const [aberto, setAberto] = useState(null)
  const [deCustom, setDeCustom] = useState('')
  const [ateCustom, setAteCustom] = useState('')
  const raiz = useRef(null)

  // Fecha o painel ao clicar fora ou apertar Esc
  useEffect(() => {
    if (!aberto) return
    function cliqueFora(e) {
      if (raiz.current && !raiz.current.contains(e.target)) setAberto(null)
    }
    function tecla(e) {
      if (e.key === 'Escape') setAberto(null)
    }
    document.addEventListener('mousedown', cliqueFora)
    document.addEventListener('keydown', tecla)
    return () => {
      document.removeEventListener('mousedown', cliqueFora)
      document.removeEventListener('keydown', tecla)
    }
  }, [aberto])

  function definir(campo, valor) {
    onChange({ ...filtros, [campo]: valor })
    setAberto(null)
  }

  function alternar(qual) {
    if (qual === 'data' && aberto !== 'data') {
      setDeCustom(filtros.data?.de ?? '')
      setAteCustom(filtros.data?.ate ?? '')
    }
    setAberto((atual) => (atual === qual ? null : qual))
  }

  function aplicarDataCustom(e) {
    e.preventDefault()
    if (!deCustom && !ateCustom) return
    definir('data', { chave: 'custom', de: deCustom, ate: ateCustom, rotulo: rotuloIntervalo(deCustom, ateCustom) })
  }

  const tickets = [
    { chave: 'estabelecimento', nome: 'Estabelecimento', valor: filtros.estabelecimento?.nome },
    { chave: 'data', nome: 'Data', valor: filtros.data?.rotulo },
    { chave: 'tipo', nome: 'Evento', valor: filtros.tipo && filtros.tipo[0].toUpperCase() + filtros.tipo.slice(1) },
    { chave: 'preco', nome: 'Preço', valor: filtros.preco?.rotulo }
  ]

  return (
    <div className="barra-pesquisa" ref={raiz}>
      <div className="campo-busca">
        <svg viewBox="0 0 24 24" aria-hidden="true" className="icone-busca">
          <circle cx="11" cy="11" r="7" fill="none" stroke="currentColor" strokeWidth="2" />
          <path d="m20 20-3.5-3.5" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
        </svg>
        <input
          type="search"
          value={filtros.texto}
          onChange={(e) => onChange({ ...filtros, texto: e.target.value })}
          placeholder="Buscar shows, promoções, karaokê..."
          aria-label="Buscar postagens"
        />
      </div>

      <div className="tickets" role="group" aria-label="Filtros">
        {tickets.map((t) => (
          <div key={t.chave} className="ticket-wrap">
            <div className={t.valor ? 'ticket ticket-ativo' : 'ticket'}>
              <button
                type="button"
                className="ticket-botao"
                aria-expanded={aberto === t.chave}
                aria-haspopup="true"
                onClick={() => alternar(t.chave)}
              >
                {t.valor ?? t.nome}
                {!t.valor && <span className="seta" aria-hidden="true">▾</span>}
              </button>
              {t.valor && (
                <button
                  type="button"
                  className="ticket-limpar"
                  aria-label={`Limpar filtro ${t.nome}`}
                  onClick={() => definir(t.chave, null)}
                >
                  ×
                </button>
              )}
            </div>

            {aberto === t.chave && (
              <div className="painel-filtro" role="menu">
                {t.chave === 'estabelecimento' && (
                  <ListaOpcoes
                    vazio="Nenhum estabelecimento cadastrado."
                    opcoes={estabelecimentos.map((e) => ({ chave: e.id, rotulo: e.nome, valor: { id: e.id, nome: e.nome } }))}
                    selecionada={filtros.estabelecimento?.id}
                    onEscolher={(v) => definir('estabelecimento', v)}
                  />
                )}

                {t.chave === 'tipo' && (
                  <ListaOpcoes
                    vazio="Nenhum tipo de evento ainda."
                    opcoes={tipos.map((tipo) => ({ chave: tipo, rotulo: tipo, valor: tipo }))}
                    selecionada={filtros.tipo}
                    onEscolher={(v) => definir('tipo', v)}
                    capitalizar
                  />
                )}

                {t.chave === 'preco' && (
                  <ListaOpcoes
                    opcoes={OPCOES_PRECO.map((p) => ({ chave: p.max, rotulo: p.rotulo, valor: p }))}
                    selecionada={filtros.preco?.max}
                    onEscolher={(v) => definir('preco', v)}
                  />
                )}

                {t.chave === 'data' && (
                  <>
                    <ListaOpcoes
                      opcoes={opcoesDeData().map((o) => ({ chave: o.chave, rotulo: o.rotulo, valor: o }))}
                      selecionada={filtros.data?.chave}
                      onEscolher={(v) => definir('data', v)}
                    />
                    <form className="intervalo-datas" onSubmit={aplicarDataCustom}>
                      <span className="discreto">Ou escolha as datas</span>
                      <div className="linha">
                        <label>
                          De
                          <input type="date" value={deCustom} onChange={(e) => setDeCustom(e.target.value)} />
                        </label>
                        <label>
                          Até
                          <input
                            type="date"
                            value={ateCustom}
                            min={deCustom || undefined}
                            onChange={(e) => setAteCustom(e.target.value)}
                          />
                        </label>
                      </div>
                      <button type="submit" className="botao-compacto" disabled={!deCustom && !ateCustom}>
                        Aplicar
                      </button>
                    </form>
                  </>
                )}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  )
}

function ListaOpcoes({ opcoes, selecionada, onEscolher, vazio, capitalizar }) {
  if (opcoes.length === 0) return <p className="discreto vazio-filtro">{vazio}</p>
  return (
    <ul className="opcoes-filtro">
      {opcoes.map((o) => (
        <li key={o.chave}>
          <button
            type="button"
            role="menuitemradio"
            aria-checked={o.chave === selecionada}
            className={o.chave === selecionada ? 'opcao opcao-selecionada' : 'opcao'}
            onClick={() => onEscolher(o.valor)}
          >
            <span className={capitalizar ? 'capitalizar' : undefined}>{o.rotulo}</span>
            {o.chave === selecionada && <span aria-hidden="true">✓</span>}
          </button>
        </li>
      ))}
    </ul>
  )
}
