const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

const moedaTaxa = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL', maximumFractionDigits: 4 });

export const reais = (valor) => moeda.format(valor);
export const taxa = (valor) => moedaTaxa.format(valor);

// A data vem como 2028-02-28. Ler por partes evita que o fuso horário troque o dia.
export const data = (iso) => iso.split('-').reverse().join('/');

export const meses = (total) => (total === 1 ? '1 mês' : `${total} meses`);
