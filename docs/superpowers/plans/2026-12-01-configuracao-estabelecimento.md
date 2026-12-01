# Configurações da conta e tema do estabelecimento — Plano

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Estabelecimento edita os dados do local e troca a senha numa página própria, e alterna o tema no painel.

**Architecture:** Dois endpoints novos em `EstabelecimentoController` (`/me` e `/me/senha`), lógica em `EstabelecimentoService`; página React `/estabelecimento/conta` no molde de `pages/Conta.jsx`; `BotaoTema` e engrenagem no topo do Painel.

**Tech Stack:** Spring Boot, JUnit 5 + Mockito, React 18 + Vite.

**Spec:** `docs/superpowers/specs/2026-12-01-configuracao-estabelecimento-design.md`

## Global Constraints
- Email não é alterável; foto não muda por estes endpoints.
- Senha atual errada → 400 (`ParametroInvalidoException`), nunca 401.
- Endpoints `/me` exigem `ROLE_ESTABELECIMENTO`; token de cliente → 403 (`AcessoNegadoException`).
- Nova senha: 6 a 72 caracteres (reusa `AlterarSenhaRequest`).

## Review Focus
- Campos opcionais enviados vazios ("") devem virar `null`, não string vazia no banco.
- Nome só com espaços → 400 (validação `@NotBlank`).
- Senha nova não pode ficar salva em texto puro (sempre `passwordEncoder.encode`).
- Atualizar dados não pode alterar `senhaHash`, `email`, `fotoUrl` nem `criadoEm`.
- Cliente com mesmo email de um estabelecimento não pode usar `/api/estabelecimentos/me`.

---

### Task 1: Backend — atualizar dados e trocar senha

**Files:**
- Create: `src/main/java/org/example/tarolando/Dto/AtualizarEstabelecimentoRequest.java`
- Modify: `Estabelecimento/Service/EstabelecimentoService.java`, `Estabelecimento/Controller/EstabelecimentoController.java`
- Test: `src/test/java/org/example/tarolando/Estabelecimento/Service/EstabelecimentoServiceTest.java`

**Interfaces (Produces):**
- `PUT /api/estabelecimentos/me` corpo `{nome, categoria, endereco, telefone}` → `EstabelecimentoEntity`
- `PUT /api/estabelecimentos/me/senha` corpo `{senhaAtual, novaSenha}` → 204
- `EstabelecimentoService.atualizarDados(String email, AtualizarEstabelecimentoRequest dados): EstabelecimentoEntity`
- `EstabelecimentoService.alterarSenha(String email, String senhaAtual, String novaSenha): void`

- [ ] Testes (Mockito): `atualizarDados_trocaSoOsCamposEditaveis` (email/senhaHash/fotoUrl intactos, nome com trim), `atualizarDados_campoVazioViraNull`, `alterarSenha_comSenhaAtualCorreta_salvaHash`, `alterarSenha_comSenhaAtualErrada_lanca400` (`ParametroInvalidoException`, `save` nunca chamado).
- [ ] Rodar `./mvnw test -Dtest=EstabelecimentoServiceTest` → falha de compilação.
- [ ] Implementar DTO (nome `@NotBlank @Size(max=120)`; demais `@Size(max=255)`), service e controller (checa `ROLE_ESTABELECIMENTO` como `ClienteController.emailDoCliente`).
- [ ] Rodar de novo → PASS. Commit.

### Task 2: Frontend — página de conta, engrenagem e tema no painel

**Files:**
- Create: `frontend/src/pages/estabelecimento/Conta.jsx`
- Modify: `frontend/src/api/tarolando.js` (`atualizarDadosEstabelecimento(dados)`, `alterarSenhaEstabelecimento(senhaAtual, novaSenha)`), `frontend/src/App.jsx` (rota protegida `/estabelecimento/conta`), `frontend/src/pages/estabelecimento/Painel.jsx` (engrenagem `Link` + `BotaoTema` no topo, como na Home)

- [ ] Implementar; formulário "Dados do local" (nome, categoria, endereço, telefone, email desabilitado) e "Trocar senha" (mesmas validações do cliente).
- [ ] `npm run build` sem erros; abrir no navegador, salvar dados, trocar senha, alternar tema. Commit.

### Task 3: Manual
- [ ] Atualizar `docs/MANUAL_DO_USUARIO.md` (Parte 2: "Minha conta" e "Tema claro e escuro"). Commit.
