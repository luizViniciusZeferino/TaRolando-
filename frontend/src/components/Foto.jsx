import { useState } from 'react'

// <img> que cai para o quadro "sem foto" quando não há URL ou quando ela não carrega
// (arquivo apagado, link externo quebrado...), em vez de mostrar o ícone de imagem quebrada.
export default function Foto({ src, alt, className = '', ...resto }) {
  // Guarda qual URL falhou: se a foto for trocada, a nova tem chance de carregar
  const [urlQueFalhou, setUrlQueFalhou] = useState(null)

  if (!src || urlQueFalhou === src) {
    return <div className={`${className} foto-vazia`.trim()}>sem foto</div>
  }

  return <img className={className || undefined} src={src} alt={alt} onError={() => setUrlQueFalhou(src)} {...resto} />
}
