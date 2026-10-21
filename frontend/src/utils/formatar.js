// Formatações compartilhadas entre o painel do estabelecimento e o feed do cliente

export function formatarData(data) {
  if (!data) return ''
  const [ano, mes, dia] = data.split('-')
  return `${dia}/${mes}/${ano}`
}

export function formatarHora(hora) {
  return hora ? hora.slice(0, 5) : ''
}

const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

// null/undefined = preço não informado (devolve ''), 0 = gratuito
export function formatarPreco(preco) {
  if (preco === null || preco === undefined) return ''
  return Number(preco) === 0 ? 'Gratuito' : moeda.format(preco)
}

// yyyy-mm-dd no fuso do navegador; toISOString() usaria UTC e erraria o dia à noite
export function paraDataIso(data) {
  const mes = String(data.getMonth() + 1).padStart(2, '0')
  const dia = String(data.getDate()).padStart(2, '0')
  return `${data.getFullYear()}-${mes}-${dia}`
}
