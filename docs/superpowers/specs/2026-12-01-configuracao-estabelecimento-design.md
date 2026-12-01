# Configurações da conta e tema no painel do estabelecimento

## Por quê
O cliente já tem a tela de conta (nome e senha) e o botão de tema claro/escuro.
O estabelecimento precisa das mesmas duas coisas no painel.

## Objetivos
- Estabelecimento edita nome, categoria, endereço e telefone e troca a senha.
- Botão de tema no topo do painel, igual ao do cliente.

## Fora do escopo
- Trocar o email (fica travado, como no cliente).
- Mover a foto do estabelecimento (continua no painel).
- Remover ou alterar o `PUT /api/estabelecimentos/atualiza/estabelecimentos` antigo.

## Abordagens
1. **Endpoints novos `/me` e `/me/senha` (escolhida)**: igual ao cliente; o id vem do token
   e a senha só muda com a senha atual.
2. Reaproveitar o PUT antigo: exige o objeto inteiro com a senha, que é re-hasheada a cada
   chamada, e permite trocar o email. Descartada.

## Design
- Backend: `PUT /api/estabelecimentos/me` (DTO `AtualizarEstabelecimentoRequest`: nome obrigatório,
  até 120; categoria, endereço, telefone opcionais) e `PUT /api/estabelecimentos/me/senha`
  (reusa `AlterarSenhaRequest`; senha atual errada responde 400, não 401). Ambos exigem
  `ROLE_ESTABELECIMENTO`.
- Frontend: página `/estabelecimento/conta` (formulários "Dados do local" e "Trocar senha"),
  engrenagem e `BotaoTema` no topo do Painel.
- Manual do usuário atualizado na parte do estabelecimento.
