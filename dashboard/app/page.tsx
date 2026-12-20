const modules = [
  { title: 'Clientes', detail: 'Cadastro, contatos e histórico', state: 'Aguardando integração' },
  { title: 'Oportunidades', detail: 'Veículos, financeiras e funil comercial', state: 'Aguardando integração' },
  { title: 'Catálogo', detail: 'Produtos e serviços', state: 'Aguardando integração' },
  { title: 'Financeiro', detail: 'Receitas, despesas e comissões', state: 'Aguardando integração' },
  { title: 'Atendimento', detail: 'Conversas e respostas rápidas', state: 'WhatsApp não conectado' },
  { title: 'Relatórios', detail: 'Indicadores e desempenho comercial', state: 'Aguardando dados' },
];

export default function Home() {
  return (
    <main>
      <header>
        <div className="brand">SOBERANO <span>CAPITAL</span></div>
        <small>BUSINESS AUTO CHAT</small>
      </header>
      <section className="hero">
        <p className="eyebrow">PAINEL ADMINISTRATIVO</p>
        <h1>Central de gestão comercial</h1>
        <p>Clientes, oportunidades, catálogo, financeiro e atendimento em uma única plataforma.</p>
      </section>
      <section className="notice" aria-live="polite">
        <strong>Ambiente de desenvolvimento</strong>
        <p>Este painel ainda não está conectado ao aplicativo nem ao servidor. Nenhum indicador abaixo representa dados reais.</p>
      </section>
      <section className="section-heading"><div><p className="eyebrow">VISÃO GERAL</p><h2>Módulos do sistema</h2></div></section>
      <section className="modules">
        {modules.map((module) => (
          <article className="module" key={module.title}>
            <div className="module-top"><h3>{module.title}</h3><span className="state">{module.state}</span></div>
            <p>{module.detail}</p>
          </article>
        ))}
      </section>
      <section className="panel">
        <p className="eyebrow">PRÓXIMA FASE</p>
        <h2>Integração segura</h2>
        <p>Antes de operar, será necessário configurar autenticação, API, banco de dados, sincronização e os serviços oficiais da Meta.</p>
        <ul>
          <li>Autenticação e níveis de acesso</li>
          <li>API para sincronizar Android e painel</li>
          <li>Banco de dados central e backups</li>
          <li>Integração WhatsApp Business Platform</li>
        </ul>
      </section>
      <footer>BusinessAutoChat • Soberano Capital • Painel demonstrativo sem conexão operacional</footer>
    </main>
  );
}
