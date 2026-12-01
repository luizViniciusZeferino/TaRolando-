import { paraDataIso } from './formatar'

/**
 * Situação da postagem do ponto de vista do cliente, para a etiqueta colorida.
 * O feed só mostra postagens ativas de hoje em diante, então "Encerrada" e
 * "Desativada" explicam ao estabelecimento por que uma postagem não aparece.
 */
export function statusPostagem(postagem, hoje = paraDataIso(new Date())) {
  if (!postagem.ativa) {
    return { chave: 'desativada', rotulo: 'Desativada', dica: 'Escondida dos clientes. Use "Ativar" para mostrar de novo.' }
  }
  if (postagem.data < hoje) {
    return { chave: 'encerrada', rotulo: 'Encerrada', dica: 'A data já passou: os clientes não veem mais esta postagem.' }
  }
  if (postagem.data === hoje) {
    return { chave: 'hoje', rotulo: 'É hoje', dica: 'Acontece hoje e está visível para os clientes.' }
  }
  return { chave: 'no-ar', rotulo: 'No ar', dica: 'Visível para os clientes.' }
}
