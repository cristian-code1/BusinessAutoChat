# Auditoria técnica inicial da consolidação

## Verificações realizadas
- `app/src/main/AndroidManifest.xml` — XML válido.
- `app/src/main/res/values/colors.xml` — XML válido.
- `app/src/main/res/values/themes.xml` — XML válido.
- `app/src/main/res/values/strings.xml` — XML válido.
- `app/src/main/res/menu/bottom_nav_menu.xml` — XML válido.
- `app/src/main/res/values-night/themes.xml` — XML válido.
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml` — XML válido.
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` — XML válido.
- `app/src/main/res/layout/fragment_client_detail.xml` — XML válido.
- `app/src/main/res/layout/fragment_clients.xml` — XML válido.
- `app/src/main/res/layout/fragment_client_form.xml` — XML válido.
- `app/src/main/res/layout/activity_main.xml` — XML válido.
- `app/src/main/res/layout/item_client.xml` — XML válido.
- `app/src/main/res/layout/fragment_dashboard.xml` — XML válido.
- `app/src/main/res/navigation/nav_graph.xml` — XML válido.
- `referencias/android-compose-prototype/android/app/src/main/AndroidManifest.xml` — XML válido.
- `backend/package.json` — JSON válido.
- `dashboard/package.json` — JSON válido.
- `Android Manifest` — cleartext desativado.
- `Android build` — não compilado: Gradle/Android SDK ausentes.
- `Backend build/testes` — não executados: dependências locais ausentes.
- `Dashboard build` — não executado: dependências locais ausentes.

## Achados que exigem trabalho antes de considerar o sistema completo
- O painel Next.js é somente uma tela inicial estática; ainda não há login, telas CRUD, integração com API nem autorização por perfil.
- O app Android existente usa XML/Fragments e Room. O protótipo Compose foi mantido em `referencias/android-compose-prototype/` para evitar substituir a implementação mais completa.
- O backend tem estrutura inicial com Prisma/PostgreSQL e webhook Meta, mas não foi iniciado, testado nem colocado em produção.
- Ainda faltam autenticação/autorização ponta a ponta, fila durável e retentativas de webhook, transferência para atendente humano, auditoria de ações comerciais e fluxos financeiros com aprovação humana.
- O projeto ainda não possui evidência de APK validado nem de painel compilado.

## Próximo trabalho recomendado sem servidor
1. Auditar e completar os fluxos Android existentes (clientes, oportunidades e respostas rápidas).
2. Transformar a tela inicial do dashboard em módulos de CRM, oportunidades, conversas e financeiro, inicialmente com dados fictícios/localizados.
3. Definir contratos tipados compartilhados entre app, painel e backend antes de conectar qualquer serviço.
4. Executar builds e testes quando Android SDK/Gradle e dependências estiverem disponíveis.

Esta auditoria é estática. Não equivale a build, teste de integração, teste de segurança ou validação de produção.


## Atualização da auditoria — numeração e continuidade

- A numeração ativa do app e do backend foi alinhada em 0.2.0.
- Removido `fallbackToDestructiveMigration()` do Room: uma alteração futura de esquema não deve apagar automaticamente os dados locais. A próxima alteração de banco deverá incluir migração explícita e teste de preservação.
- O DAO de clientes passou de `REPLACE` para `ABORT` em novos cadastros, evitando substituir silenciosamente um registro com o mesmo ID e disparar efeitos de chave estrangeira.
- O `BootReceiver` passou a `exported=false`, pois não precisa receber broadcasts de outros aplicativos.
- Ainda não foi executada compilação Android: este ambiente não possui Android SDK/Gradle configurados. As alterações acima são revisão estática, não validação de build.

## Pendências prioritárias identificadas

1. `ProductsFragment` grava oportunidades de veículos na tabela `products`, reaproveitando campos como estoque e categoria para parcelas vencidas e financeira. Isso mistura conceitos de produto e oportunidade. Separar as entidades exige migração que preserve os registros existentes; não fazer conversão automática sem identificar os dados legados.
2. `RepliesFragment` ainda é placeholder, embora entidade e DAO de respostas rápidas existam.
3. O `BootReceiver` ainda não reprograma mensagens; não há automação de envio implementada.
4. O app ainda não possui autenticação de usuário nem integração autenticada com backend.

5. O módulo de respostas rápidas foi implementado no app: cadastro, edição, exclusão e cópia para a área de transferência, com categorias locais. A cópia não dispara envio pelo WhatsApp.

## Atualização — separação de oportunidades e catálogo (2026-12-20)

- Criada a entidade Room `Opportunity` e o DAO `OpportunityDao`, com tabela própria `opportunities`.
- O formulário de oportunidades grava e consulta exclusivamente `opportunities`; foi criada também uma tela independente de catálogo (`CatalogFragment`) para produtos e serviços.
- A tabela `products` e seu DAO foram mantidos, sem exclusão ou reaproveitamento para oportunidades novas.
- Banco Room atualizado de versão 1 para 2 com migração explícita `MIGRATION_1_2`.
- A migração copia para `opportunities` apenas registros legados cujo campo `description` corresponde ao padrão `Proprietário:... | WhatsApp:...`. Os registros originais permanecem em `products` como cópia preservada; os demais produtos não são migrados.
- A navegação inferior passou a exibir “Catálogo” e “Oportunidades” como módulos separados. O catálogo usa `ProductDao`; oportunidades usam `OpportunityDao`.
- Não foi possível executar build Android neste ambiente: o pacote não contém Gradle Wrapper e o ambiente não tem Android SDK/Gradle configurados. A alteração ainda precisa de compilação e teste de migração em dispositivo/emulador antes de distribuição.

## Etapa seguinte — funil comercial de oportunidades (versão local)

Implementado no código-fonte nesta etapa:
- Etapas controladas: nova, em contato, em análise, proposta, negociação, convertida e perdida.
- Vínculo opcional entre oportunidade e cliente existente, usando `clientId` sem obrigar o preenchimento.
- Histórico cronológico independente por oportunidade, com eventos de criação, atualização, mudança de etapa e observações manuais.
- Exclusão de oportunidade também remove seus registros de histórico, evitando registros órfãos.
- Migração Room 2→3 adiciona `clientId` nullable, cria `opportunity_history` e gera um registro inicial para cada oportunidade já existente.
- Dados anteriores permanecem preservados; oportunidades antigas não são obrigadas a ter cliente associado.

Validação realizada nesta etapa:
- Migração SQL 2→3 executada em SQLite de teste: oportunidade preservada, `clientId` permaneceu nulo e histórico inicial foi criado.
- XML (15 arquivos) e JSON do projeto parseados sem erros.
- APK ainda não compilado e fluxo de interface ainda não testado em dispositivo. O ambiente continua sem Gradle Wrapper/SDK Android configurados; não declarar build aprovado.

## Painel de indicadores comerciais (2026-12-20)

Implementado no código-fonte:
- Total de oportunidades cadastradas.
- Total de oportunidades convertidas.
- Soma dos valores de quitação das oportunidades em andamento (exclui convertidas e perdidas).
- Quantidade de oportunidades por etapa do funil.
- Indicadores continuam locais, calculados pelo Room no próprio aparelho.
- O valor de quitação é explicitamente identificado como referência de dívida/negociação, não como faturamento, comissão ou lucro.

Validação desta etapa:
- Os 15 arquivos XML do app foram analisados pelo parser XML sem erros.
- Os IDs usados pelo ViewBinding no painel foram conferidos e estão presentes no layout.
- O DAO utiliza consultas agregadas de leitura; não foi necessária nova migração de banco.
- Não há Gradle/Gradle Wrapper nem Android SDK neste ambiente; portanto, não houve compilação APK nem teste de interface em dispositivo.


## Atualização — módulo financeiro local

- Banco Room atualizado da versão 3 para a 4 com migração aditiva `MIGRATION_3_4`.
- Criada entidade `FinanceEntry` e DAO `FinanceDao`.
- Tipos: receita, despesa e comissão; estados: pendente e pago.
- Indicadores: recebido, despesas pagas, saldo realizado, a receber e despesas pendentes.
- A tela financeira é acessada pelo painel inicial, sem acrescentar item à barra inferior.
- Valores de quitação das oportunidades não são usados como receita ou lucro.
- Dados locais; backend, sincronização e integração bancária não foram ativados.
- Ainda não há edição, vencimento na interface, comprovantes ou relatórios por período.
- Compilação e teste em aparelho permanecem pendentes e não foram iniciados.

## Atualização — evolução do módulo financeiro e painel web

- O formulário financeiro agora permite criar e editar lançamentos, definir/remover vencimento, editar categoria e observações e alternar entre pendente e pago/recebido.
- A listagem sinaliza vencimentos atrasados e permite reabrir uma pendência. A exclusão continua exigindo confirmação.
- O resumo apresenta totais gerais e recebimentos/despesas pagas no mês corrente, calculados por `paidAt`.
- O DAO financeiro ganhou consultas por intervalo de datas. Não houve alteração do esquema Room nesta etapa, portanto a versão do banco permanece 4.
- O painel web foi reorganizado em módulos (Clientes, Oportunidades, Catálogo, Financeiro, Atendimento e Relatórios) e declara explicitamente que está em ambiente demonstrativo, sem API, sem dados reais e sem conexão operacional.
- Validações executadas nesta etapa: sintaxe de XML e JSON; inspeção das consultas SQL e dos IDs de binding; testes SQLite isolados dos agregados financeiros; integridade do arquivo ZIP.
- Não foi executada compilação Android nem build Next.js. Não houve inicialização de backend, banco externo, Docker, webhook, Meta, OpenAI ou deploy.
