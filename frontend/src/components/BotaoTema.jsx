import { useState } from 'react'

// Alterna entre tema escuro e claro. A escolha fica no localStorage; sem escolha,
// o script do index.html segue o tema do sistema antes da primeira pintura.
const CHAVE = 'tarolando.tema'

function temaAtual() {
  return document.documentElement.dataset.tema === 'claro' ? 'claro' : 'escuro'
}

export default function BotaoTema() {
  const [tema, setTema] = useState(temaAtual)
  const proximo = tema === 'claro' ? 'escuro' : 'claro'
  const rotulo = `Mudar para o tema ${proximo}`

  function alternar() {
    document.documentElement.dataset.tema = proximo
    localStorage.setItem(CHAVE, proximo)
    setTema(proximo)
  }

  return (
    <button type="button" className="botao-secundario botao-icone botao-tema" onClick={alternar} aria-label={rotulo} title={rotulo}>
      {/* Mostra o tema para onde vai: lua no claro, sol no escuro */}
      {tema === 'claro' ? (
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" />
        </svg>
      ) : (
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <circle cx="12" cy="12" r="4" />
          <path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M4.93 19.07l1.41-1.41M17.66 6.34l1.41-1.41" />
        </svg>
      )}
    </button>
  )
}
