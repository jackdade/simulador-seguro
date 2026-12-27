async function chamar(caminho, opcoes) {
  let resposta;
  try {
    resposta = await fetch(`/api${caminho}`, opcoes);
  } catch {
    throw { mensagem: 'O servidor não respondeu. Verifique se ele está ligado e tente de novo.', campos: {} };
  }
  const corpo = await resposta.json().catch(() => null);
  if (!resposta.ok) {
    throw {
      mensagem: corpo?.detail ?? 'O servidor não conseguiu responder. Tente de novo em instantes.',
      campos: corpo?.campos ?? {},
    };
  }
  return corpo;
}

export const listarProdutos = () => chamar('/produtos');
export const listarSimulacoes = () => chamar('/simulacoes');
export const simular = (pedido) =>
  chamar('/simulacoes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(pedido),
  });
