// Mesmos limites do backend (FotoStorage e spring.servlet.multipart.max-file-size)
export const TIPOS_FOTO = ['image/jpeg', 'image/png', 'image/webp']
const TAMANHO_MAXIMO_FOTO = 5 * 1024 * 1024

// Devolve a mensagem de erro, ou null se o arquivo pode ser enviado
export function validarFoto(arquivo) {
  if (!TIPOS_FOTO.includes(arquivo.type)) return 'A foto precisa ser JPG, PNG ou WEBP.'
  if (arquivo.size > TAMANHO_MAXIMO_FOTO) return 'A foto deve ter no máximo 5 MB.'
  return null
}
