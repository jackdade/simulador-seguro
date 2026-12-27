# Simulador de seguro prestamista

O seguro prestamista quita um empréstimo se algo acontecer com quem o contratou. Este sistema calcula quanto ele custa, explica o cálculo e guarda as simulações.

![Tela do simulador](docs/tela.png)

**Feito com** Java 17, Spring Boot, PostgreSQL e React.

## Rodar

**Com Docker** (tela, API e PostgreSQL):

```bash
cp .env.example .env    # abra o .env e escolha uma senha
docker compose up --build
```

**Sem Docker nem banco**, com Java 17 e Node 22. Os dados ficam na memória e somem ao fechar:

```bash
cd frontend && npm ci && npm run build
cd ../backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Nos dois casos, abra http://localhost:8080.

## Como o preço é calculado

```
parcela = valor do empréstimo × taxa ÷ 1.000    (arredondada em centavos)
total   = parcela × meses                       (nunca menor que o mínimo do produto)
```

Exemplo: R$ 50.000,00 com taxa de 0,35 por 24 meses dá R$ 17,50 por mês e R$ 420,00 no total.

O sistema recusa a simulação quando:

- o CPF não é válido;
- a idade está fora da faixa do produto;
- o contrato já acabou ou o seguro cobriria mais de 120 meses.

O mês atual e o mês do fim do contrato contam inteiros.

## Decisões

- **As regras ficam no servidor.** A tela só mostra as mensagens. Quem chamar a API direto passa pelas mesmas regras.
- **O CPF completo não sai da API.** As respostas trazem `***.456.789-**`.
- **Dinheiro usa `BigDecimal`.** `double` erra centavos.
- **A data de hoje é injetada** (`Clock`), para os testes de idade e prazo não quebrarem com o tempo.
- **A senha do banco vem do ambiente**, nunca do código.

## API

| Método | Caminho | O que faz |
| --- | --- | --- |
| GET | `/api/produtos` | Lista os produtos |
| POST | `/api/produtos` | Cadastra um produto |
| GET | `/api/simulacoes` | Lista as 50 últimas simulações |
| POST | `/api/simulacoes` | Calcula e grava uma simulação |

Os erros trazem uma mensagem por campo:

```json
{ "status": 422, "detail": "O prazo máximo é de 120 meses.", "campos": { "fimContrato": "O prazo máximo é de 120 meses." } }
```

## Testes

```bash
cd backend && ./mvnw verify
```

São 20 testes do cálculo e da API, com os limites de idade, prazo e valor.

## O que falta

- Login. Sem ele, qualquer pessoa com acesso ao endereço vê a lista, então não use com dados reais.
- Tela para cadastrar produtos. Hoje o cadastro é só pela API.
- Migrações de banco com Flyway.

Os produtos e as taxas são fictícios.
