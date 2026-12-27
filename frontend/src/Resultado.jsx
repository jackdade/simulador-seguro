import { useEffect, useRef } from 'react';
import { data, meses, reais } from './formato.js';

export default function Resultado({ simulacao }) {
  const secao = useRef(null);

  // No celular o resultado fica abaixo do formulário, então a página vai até ele.
  useEffect(() => {
    if (simulacao && window.matchMedia('(max-width: 860px)').matches) secao.current.scrollIntoView();
  }, [simulacao]);

  return (
    <section className="resultado" ref={secao} aria-live="polite" aria-label="Resultado da simulação">
      <div className="fixo">{simulacao ? <Calculo key={simulacao.id} {...simulacao} /> : <Espera />}</div>
    </section>
  );
}

function Espera() {
  return (
    <>
      <h2>Cada traço é um mês protegido</h2>
      <Prazo total={24} />
      <p>Preencha os dados do empréstimo para ver o preço e o prazo de cobertura.</p>
    </>
  );
}

function Calculo({ produto, meses: total, premioMensal, premioTotal, fimContrato, valorSegurado }) {
  const cobrouMinimo = Math.abs(premioMensal * total - premioTotal) >= 0.005;
  return (
    <>
      <h2>{produto}</h2>
      <p className="total">{reais(premioTotal)}</p>
      <p>
        {cobrouMinimo
          ? 'É o valor mínimo deste produto. O cálculo pelo prazo ficaria abaixo dele.'
          : `São ${reais(premioMensal)} por mês, durante ${meses(total)}.`}
      </p>
      <Prazo total={total} preenchido />
      <p>
        {meses(total)} de proteção para {reais(valorSegurado)}, até {data(fimContrato)}.
      </p>
    </>
  );
}

/** Um traço por mês, em linhas de 12: cada linha é um ano. */
function Prazo({ total, preenchido }) {
  return (
    <div className={preenchido ? 'prazo preenchido' : 'prazo'} aria-hidden="true">
      {Array.from({ length: total }, (_, i) => (
        <span key={i} style={{ '--i': i }} />
      ))}
    </div>
  );
}
