# BusinessAutoChat — consolidação segura (Soberano Capital)

## Objetivo desta cópia
Esta pasta é uma consolidação de preservação e continuidade. Nenhum ZIP de origem foi alterado; todos estão em `historico-fontes/`.

## Estrutura selecionada
- `app/`: aplicativo Android Kotlin existente, baseado na árvore recuperada mais completa (XML/Fragments, Room, navegação e CRM inicial).
- `backend/`: backend TypeScript/Express com Prisma/PostgreSQL, webhook Meta e serviço inicial de IA, recuperado do pacote com backend. **Não foi iniciado nem publicado.**
- `dashboard/`: painel Next.js inicial copiado do pacote `BusinessAutoChat-Novo.zip`. É apenas uma tela administrativa estática de partida; não tem autenticação nem conexão funcional com API.
- `referencias/android-compose-prototype/`: protótipo Android Compose mantido separado. Não foi misturado ao app atual porque usa outro namespace e outra implementação.
- `historico-fontes/`: cópias byte a byte dos ZIPs disponíveis para recuperação futura.
- `RECUPERACAO_E_AUDITORIA.md`: relatório da etapa anterior.

## Decisão de consolidação
A base Android/XML + backend/Prisma foi escolhida porque contém mais funcionalidades persistentes de CRM e uma integração backend mais estruturada. O painel Next.js do pacote mais recente foi acrescentado sem substituir os componentes existentes. O app Compose foi preservado como referência separada.

## Estado real — não confundir código com produto validado
- A numeração de referência do app e do backend permanece em `0.2.0`.
- Esta consolidação é uma base de desenvolvimento recuperada, ainda não validada para produção.
- O ZIP `BusinessAutoChat-com-backend-inicial(1).zip` está preservado, mas apresentou erro de diretório central ao validar o arquivo. A cópia sem `(1)` está íntegra.
- Não foi executado servidor, banco de dados, Docker, webhook, Meta Cloud API ou integração OpenAI.
- Não foi gerado APK nem compilado o painel. O ambiente não possui Android SDK/Gradle; dependências do painel/backend não foram instaladas.
- Nenhuma credencial, token ou senha real foi adicionada.

## Próxima ordem recomendada (sem servidor)
1. Continuar a revisão do Android, corrigir fluxos e separar corretamente produtos de oportunidades.
2. Revisar o painel web e construir telas reais de CRM, funil e financeiro, sem conexão de produção.
3. Definir contratos de API e modelos de dados para integrar app, painel e backend depois.
4. Fazer testes estáticos e builds locais quando o ambiente Android estiver disponível.
5. Somente depois, por autorização específica, configurar banco, servidor e integrações externas.

## Regra de segurança
Não inserir tokens ou senhas nos arquivos. Não enviar `.env`, builds, caches ou dados reais de clientes ao Git. Operações financeiras e compromissos comerciais exigem aprovação humana.


## Estado do aplicativo Android

- O módulo de oportunidades de veículos usa uma tabela Room própria (`opportunities`).
- O catálogo de produtos/serviços possui tela própria e usa a tabela `products`.
- A atualização do banco usa migração Room 1 → 2 e preserva os registros anteriores.
- A versão de desenvolvimento permanece em `0.2.0`; não há release `1.0.0` definida.

### Funil comercial local de oportunidades

O módulo de oportunidades possui etapas comerciais controladas (nova, em contato, em análise, proposta, negociação, convertida e perdida), vínculo opcional com um cliente já cadastrado e histórico cronológico de eventos e observações. A migração local Room 2→3 preserva oportunidades existentes e cria histórico inicial. Esses recursos ainda precisam de compilação Android e teste em dispositivo antes de serem considerados validados em execução.

### Painel comercial local

A tela inicial acompanha clientes, atendimentos pendentes e mensagens agendadas, além de indicadores de oportunidades: total cadastrado, convertidas, soma dos valores de quitação ainda em andamento e distribuição por etapa. A soma de quitação não é receita nem lucro. Os dados são lidos do banco Room local; sincronização e painel web conectado ainda não estão ativos. A tela precisa passar por build Android e teste em aparelho antes de distribuição.


## Módulo financeiro local (versão do banco 4)

O aplicativo possui um módulo financeiro local acessível pelo botão **Abrir controle financeiro** no painel inicial. Ele registra receitas, despesas e comissões, cada uma como pendente ou paga/recebida. O resumo separa valores recebidos, despesas pagas, saldo realizado, valores a receber e despesas pendentes. O saldo realizado é calculado como receitas e comissões efetivamente recebidas menos despesas efetivamente pagas.

Os valores de quitação dos veículos permanecem exclusivamente no módulo de oportunidades e não entram no cálculo financeiro. Os lançamentos ficam no banco Room do aparelho; não há sincronização ou servidor nesta etapa. A migração Room 3→4 cria a tabela `finance_entries` e seus índices sem modificar os registros anteriores.

Limitações atuais: ainda não há anexos de comprovantes, conciliação bancária, exportação financeira ou relatórios detalhados por categoria. Os vínculos com cliente e oportunidade são referências locais opcionais.

### Estado atual — módulo financeiro e painel web

O módulo financeiro local permite criar e editar receitas, despesas e comissões, definir vencimentos, marcar/reabrir pagamentos e consultar totais gerais e do mês corrente. O painel web é uma estrutura visual demonstrativa e ainda não está conectado à API ou ao banco central. A compilação Android e o build do painel permanecem pendentes de validação.

## Identidade visual do aplicativo

O ícone oficial do Android usa a imagem quadrada enviada pelo usuário em 19/12/2026, com escudo, coroa e S dourados sobre fundo preto. Os ícones legados por densidade usam a arte integral; o ícone adaptativo posiciona a mesma arte dentro da área segura para reduzir cortes causados pelas máscaras dos fabricantes. A paleta do app foi alinhada ao preto e dourado. O painel web ainda precisa receber a identidade visual final.

## Vínculos financeiros

Os lançamentos financeiros podem ser associados opcionalmente a um cliente e a uma oportunidade de veículo. Esses vínculos são referências internas; não representam confirmação de pagamento, aprovação de crédito ou receita automaticamente gerada.


## Preparação para compilação

- A autorização do usuário para concluir as etapas até a compilação foi recebida em 20/12/2026.
- O workflow `.github/workflows/android-apk.yml` está preparado para compilar `assembleDebug` no GitHub Actions com Java 17, Android SDK e Gradle 8.9, e publicar o APK como artefato.
- Nesta máquina de trabalho não há Android SDK, Gradle instalado nem Gradle Wrapper no projeto. A rede também não resolve o host de distribuição do Gradle; por isso, a compilação local não pode ser executada neste ambiente.
- Nenhum APK é declarado como gerado. É necessário executar o workflow em um repositório GitHub acessível ou disponibilizar um ambiente com Android SDK e Gradle.
- Backend, banco PostgreSQL, WhatsApp Meta, IA e sincronização permanecem sem implantação; o app e o painel não devem ser tratados como produto conectado em produção.
