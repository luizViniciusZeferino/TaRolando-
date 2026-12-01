import Foto from './Foto'
import Icone from './Icone'
import { formatarData, formatarHora, formatarPreco } from '../utils/formatar'
import { statusPostagem } from '../utils/status'

// Card de uma postagem como o cliente vê no feed. Também serve de prévia ao vivo
// no formulário do estabelecimento, por isso aceita uma postagem ainda não salva.
export default function CartaoFeed({ postagem: p, nomeEstabelecimento, fotoLazy = false }) {
  const preco = formatarPreco(p.preco)
  const status = p.data ? statusPostagem({ ...p, ativa: true }) : null
  // No feed tudo já está "no ar"; só vale a pena sinalizar o que é hoje ou já passou
  const mostrarStatus = status && status.chave !== 'no-ar'

  return (
    <article className="cartao-feed">
      <Foto src={p.fotoUrl} alt={p.titulo} loading={fotoLazy ? 'lazy' : undefined} />
      <div className="corpo-feed">
        <div className="cabecalho-postagem">
          {p.tipo && <span className="etiqueta">{p.tipo}</span>}
          {mostrarStatus && <span className={`status status-${status.chave}`}>{status.rotulo}</span>}
          {preco && <span className={Number(p.preco) === 0 ? 'preco preco-gratis' : 'preco'}>{preco}</span>}
        </div>
        <h3>{p.titulo}</h3>
        <p className="local-feed">{nomeEstabelecimento ?? p.estabelecimento?.nome}</p>
        {p.data && (
          <p className="meta-postagem">
            <Icone nome="calendario" tamanho={14} />
            {formatarData(p.data)}
            {p.horaInicio && (
              <>
                <Icone nome="relogio" tamanho={14} />
                {formatarHora(p.horaInicio)}
                {p.horaFim && ` às ${formatarHora(p.horaFim)}`}
              </>
            )}
          </p>
        )}
        {p.descricao && <p className="descricao-feed">{p.descricao}</p>}
      </div>
    </article>
  )
}
