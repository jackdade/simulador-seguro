import { useEffect, useState } from 'react';
import { listarProdutos, listarSimulacoes, simular } from './api.js';
import Formulario from './Formulario.jsx';
import Resultado from './Resultado.jsx';
import Historico from './Historico.jsx';

export default function App() {
  const [produtos, setProdutos] = useState([]);
  const [simulacoes, setSimulacoes] = useState([]);
  const [resultado, setResultado] = useState(null);
  const [falha, setFalha] = useState('');

  useEffect(() => {
    Promise.all([listarProdutos(), listarSimulacoes()])
      .then(([listaProdutos, listaSimulacoes]) => {
        setProdutos(listaProdutos);
        setSimulacoes(listaSimulacoes);
      })
      .catch((erro) => setFalha(erro.mensagem));
  }, []);

  async function aoSimular(pedido) {
    const nova = await simular(pedido);
    setResultado(nova);
    setSimulacoes((atuais) => [nova, ...atuais].slice(0, 50));
  }

  return (
    <>
      <header className="topo">
        <h1>Quanto custa proteger este empréstimo?</h1>
        <p>O seguro prestamista quita a dívida se algo acontecer com quem pegou o empréstimo.</p>
      </header>
      <main>
        {falha && <p className="falha" role="alert">{falha}</p>}
        <div className="simulador">
          <Formulario produtos={produtos} aoSimular={aoSimular} />
          <Resultado simulacao={resultado} />
        </div>
        <Historico simulacoes={simulacoes} />
      </main>
    </>
  );
}
