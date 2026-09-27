import { useEffect, useState } from 'react'
import { useAuth } from '../auth/AuthContext'
import { buscarEstabelecimentos } from '../api/tarolando'
import { sessaoInvalida } from '../api/http'

export default function Home() {
  const { sair } = useAuth()
  const [estabelecimentos, setEstabelecimentos] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')

  useEffect(() => {
    let ativo = true

    buscarEstabelecimentos()
      .then((lista) => {
        if (ativo) setEstabelecimentos(lista ?? [])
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
        if (ativo) setCarregando(false)
      })

    return () => {
      ativo = false
    }
  }, [sair])

  return (
    <div className="pagina">
      <header className="topo">
        <h1 className="marca marca-pequena">Tá<span>Rolando</span></h1>
        <button type="button" className="botao-secundario" onClick={sair}>
          Sair
        </button>
      </header>

      <main>
        <h2>Estabelecimentos</h2>

        {carregando && <p className="aviso">Carregando...</p>}
        {erro && <p className="alerta">{erro}</p>}
        {!carregando && !erro && estabelecimentos.length === 0 && (
          <p className="aviso">Nenhum estabelecimento cadastrado ainda.</p>
        )}

        <ul className="grade">
          {estabelecimentos.map((e) => (
            <li key={e.id} className="cartao-lugar">
              {e.fotoUrl ? (
                <img src={e.fotoUrl} alt={e.nome} />
              ) : (
                <div className="foto-vazia">sem foto</div>
              )}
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
