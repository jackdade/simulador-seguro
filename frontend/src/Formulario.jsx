import { useRef, useState } from 'react';
import { IMaskInput } from 'react-imask';
import { reais, taxa } from './formato.js';

const VAZIO = {
  produtoId: '',
  valorSegurado: '',
  fimContrato: '',
  numeroContrato: '',
  nome: '',
  cpf: '',
  dataNascimento: '',
};

export default function Formulario({ produtos, aoSimular }) {
  const [dados, setDados] = useState(VAZIO);
  const [erros, setErros] = useState({});
  const [aviso, setAviso] = useState('');
  const [enviando, setEnviando] = useState(false);
  const formulario = useRef(null);

  const produto = produtos.find((p) => p.id === Number(dados.produtoId));

  function mudar(campo, valor) {
    setDados((atual) => ({ ...atual, [campo]: valor }));
    setErros((atual) => ({ ...atual, [campo]: undefined }));
  }

  async function enviar(evento) {
    evento.preventDefault();
    setEnviando(true);
    setAviso('');
    try {
      await aoSimular({
        ...dados,
        produtoId: dados.produtoId || null,
        valorSegurado: dados.valorSegurado || null,
        fimContrato: dados.fimContrato || null,
        dataNascimento: dados.dataNascimento || null,
      });
      setErros({});
    } catch (erro) {
      const campos = erro.campos ?? {};
      setErros(campos);
      if (Object.keys(campos).length === 0) setAviso(erro.mensagem);
      const primeiro = Object.keys(VAZIO).find((campo) => campos[campo]);
      if (primeiro) formulario.current.querySelector(`#${primeiro}`).focus();
    } finally {
      setEnviando(false);
    }
  }

  // Atributos iguais em todos os campos, com o erro ligado ao campo para leitores de tela.
  const campo = (nome) => ({
    id: nome,
    name: nome,
    value: dados[nome],
    'aria-invalid': Boolean(erros[nome]),
    'aria-describedby': erros[nome] ? `${nome}-erro` : undefined,
  });
  const nativo = (nome) => ({ ...campo(nome), onChange: (e) => mudar(nome, e.target.value) });

  return (
    <form className="formulario" ref={formulario} onSubmit={enviar} noValidate>
      <fieldset>
        <legend>O empréstimo</legend>
        <Campo nome="valorSegurado" rotulo="Valor do empréstimo" erro={erros.valorSegurado}>
          <IMaskInput
            {...campo('valorSegurado')}
            mask="R$ num"
            blocks={{
              num: { mask: Number, scale: 2, padFractionalZeros: true, thousandsSeparator: '.', radix: ',', mapToRadix: ['.'], min: 0, max: 999999999999 },
            }}
            unmask
            onAccept={(valor) => mudar('valorSegurado', valor)}
            inputMode="decimal"
            placeholder="R$ 50.000,00"
          />
        </Campo>
        <Campo nome="fimContrato" rotulo="Última parcela em" erro={erros.fimContrato}>
          <input type="date" {...nativo('fimContrato')} />
        </Campo>
        <Campo nome="numeroContrato" rotulo="Número do contrato" erro={erros.numeroContrato} largo>
          <input type="text" maxLength={40} {...nativo('numeroContrato')} />
        </Campo>
      </fieldset>

      <fieldset>
        <legend>Quem será segurado</legend>
        <Campo nome="nome" rotulo="Nome completo" erro={erros.nome} largo>
          <input type="text" autoComplete="off" maxLength={120} {...nativo('nome')} />
        </Campo>
        <Campo nome="cpf" rotulo="CPF" erro={erros.cpf}>
          <IMaskInput
            {...campo('cpf')}
            mask="000.000.000-00"
            onAccept={(valor) => mudar('cpf', valor)}
            inputMode="numeric"
            autoComplete="off"
            placeholder="000.000.000-00"
          />
        </Campo>
        <Campo nome="dataNascimento" rotulo="Data de nascimento" erro={erros.dataNascimento}>
          <input type="date" {...nativo('dataNascimento')} />
        </Campo>
      </fieldset>

      <fieldset>
        <legend>O seguro</legend>
        <Campo nome="produtoId" rotulo="Produto" erro={erros.produtoId} largo>
          <select {...nativo('produtoId')}>
            <option value="">Escolha um produto</option>
            {produtos.map((p) => (
              <option key={p.id} value={p.id}>{p.nome}</option>
            ))}
          </select>
        </Campo>
        {produto && (
          <p className="dica">
            Para pessoas de {produto.idadeMinima} a {produto.idadeMaxima} anos. Custa {taxa(produto.taxaPorMil)} por
            mês a cada {reais(1000)}, com total mínimo de {reais(produto.premioMinimo)}.
          </p>
        )}
      </fieldset>

      {aviso && <p className="falha" role="alert">{aviso}</p>}
      <button type="submit" disabled={enviando}>{enviando ? 'Simulando…' : 'Simular seguro'}</button>
    </form>
  );
}

function Campo({ nome, rotulo, erro, largo, children }) {
  return (
    <div className={largo ? 'campo largo' : 'campo'}>
      <label htmlFor={nome}>{rotulo}</label>
      {children}
      {erro && <p className="erro" id={`${nome}-erro`}>{erro}</p>}
    </div>
  );
}
