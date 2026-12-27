import { data, meses, reais } from './formato.js';

export default function Historico({ simulacoes }) {
  return (
    <section className="historico">
      <h2>Últimas simulações</h2>
      {simulacoes.length === 0 ? (
        <p>As simulações que você fizer aparecem aqui.</p>
      ) : (
        <div className="rolagem" tabIndex={0} role="region" aria-label="Tabela de simulações">
          <table>
            <thead>
              <tr>
                <th>Segurado</th>
                <th>Contrato</th>
                <th>Produto</th>
                <th className="numero">Empréstimo</th>
                <th className="numero">Prazo</th>
                <th className="numero">Total do seguro</th>
              </tr>
            </thead>
            <tbody>
              {simulacoes.map((s) => (
                <tr key={s.id}>
                  <td>{s.nome}<small>{s.cpf}</small></td>
                  <td>{s.numeroContrato}<small>até {data(s.fimContrato)}</small></td>
                  <td>{s.produto}</td>
                  <td className="numero">{reais(s.valorSegurado)}</td>
                  <td className="numero">{meses(s.meses)}</td>
                  <td className="numero forte">{reais(s.premioTotal)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
