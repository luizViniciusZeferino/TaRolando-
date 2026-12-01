import { useEffect, useRef } from 'react'

// Campo de busca do topo. A tecla "/" foca o campo de qualquer lugar da página
// (como no GitHub/Linear) e Esc limpa e tira o foco.
export default function CampoBusca({ valor, onChange }) {
  const campo = useRef(null)

  useEffect(() => {
    function atalho(e) {
      if (e.key !== '/' || e.ctrlKey || e.metaKey || e.altKey) return
      const alvo = e.target
      const digitando = alvo.isContentEditable || ['INPUT', 'TEXTAREA', 'SELECT'].includes(alvo.tagName)
      if (digitando) return
      e.preventDefault()
      campo.current?.focus()
    }
    document.addEventListener('keydown', atalho)
    return () => document.removeEventListener('keydown', atalho)
  }, [])

  function tecla(e) {
    if (e.key === 'Escape') {
      onChange('')
      campo.current?.blur()
    }
  }

  return (
    <div className="campo-busca">
      <svg viewBox="0 0 24 24" aria-hidden="true" className="icone-busca">
        <circle cx="11" cy="11" r="7" fill="none" stroke="currentColor" strokeWidth="2" />
        <path d="m20 20-3.5-3.5" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
      </svg>
      <input
        ref={campo}
        type="search"
        value={valor}
        onChange={(e) => onChange(e.target.value)}
        onKeyDown={tecla}
        placeholder="Buscar shows, promoções, karaokê..."
        aria-label="Buscar postagens"
        aria-keyshortcuts="/"
      />
      {!valor && (
        <kbd className="atalho-busca" aria-hidden="true">
          /
        </kbd>
      )}
    </div>
  )
}
