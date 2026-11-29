# Atividade de caixa branca — Cenário 3

Análise da classe Java `ProcessadorPedidos`, responsável por somar preços, aplicar desconto VIP e calcular acréscimos de pagamento. A análise estática está na aba CAIXA BRANCA (ESTÁTICO) de `PLANO_DE_TESTE.xlsx`. Este relatório é parcial (etapas 1 e 2); execução dos testes e comparação com o revisado serão acrescentadas na etapa 3.

## Código original

Transcrito do print do enunciado, preservando a numeração de linhas. Para compilar: `javac -d build/original original/ProcessadorPedidos.java`. Requer JDK. A compilação foi verificada; os testes abaixo ainda não foram executados.

## Grafos e convenções

Os diagramas foram produzidos com Graphviz; os arquivos DOT são fontes editáveis. Cada grafo tem entrada e saída únicas (inclusive saída excepcional), P=1. Arestas numeradas E1... e nós numerados estão nas imagens e fontes. Arestas tracejadas representam exceções. O `&&` é separado em duas decisões por causa do curto-circuito. O switch tem três destinos normais e um excepcional. O catch é um bloco, não uma decisão adicional independente. Não se modelam falhas de JVM (Error), nem exceções de índice impossíveis sob o controle do laço: o vetor é localmente referenciado, seu comprimento é fixo e o índice é verificado antes do acesso.

### calcularAcrescimo

![Grafo calcularAcrescimo](diagramas/calcularAcrescimo.png)

N=14, E=17, P=1. V(G)=17−14+2=5. Verificação por saídas excedentes: switch com 4 destinos contribui 3; if com 2 destinos contribui 1; mais 1 = 5. A entrada pagamento nulo provoca NullPointerException, propagada ao chamador.

| Caminho | Nós | Condição |
|---|---|---|
| C1 | 1-2-3-4-5-11-12-13 | PIX |
| C2 | 1-2-3-6-7-9-11-12-13 | Crédito, parcelas > 1 |
| C3 | 1-2-3-6-8-9-11-12-13 | Crédito, parcelas <= 1 |
| C4 | 1-2-3-10-11-12-13 | Outro pagamento não nulo |
| C5 | 1-2-3-14-13 | Pagamento nulo |

### processar

![Grafo processar](diagramas/processar.png)

N=18, E=24, P=1. V(G)=24−18+2=8. Verificação: cinco decisões binárias (teste do for, preço >=0, vip, subtotal >100, total >=0) e dois desvios excepcionais (precos.length com vetor nulo e chamada de calcularAcrescimo com pagamento nulo), mais 1 = 8. A chamada é tratada como um nó; seu fluxo interno consta no primeiro grafo.

| Caminho | Nós | Condição |
|---|---|---|
| P1 | 1-2-3-4-5-9-11-12-13-14-16-17 | Vetor vazio, não VIP, PIX |
| P2 | 1-2-3-4-5-6-7-8-5-9-11-12-13-14-16-17 | Um preço válido, não VIP |
| P3 | 1-2-3-4-5-6-8-5-9-11-12-13-14-16-17 | Um preço negativo, não VIP |
| P4 | 1-2-3-4-5-6-7-8-5-9-18-10-11-12-13-14-16-17 | Um preço >100, VIP |
| P5 | 1-2-3-4-5-6-7-8-5-9-11-12-16-17 | Subclasse de teste retorna NaN, um preço válido, não VIP |
| P6 | 1-2-3-4-5-15-16-17 | Vetor nulo |
| P7 | 1-2-3-4-5-9-11-15-16-17 | Vetor vazio, pagamento nulo, não VIP |
| P8 | 1-2-3-4-5-9-18-11-12-13-14-16-17 | Vetor vazio, VIP, PIX |

Cada caminho acrescenta pelo menos uma aresta ainda não percorrida pelos anteriores, garantindo independência linear dos vetores de incidência de arestas. Repetições adicionais do laço são testes complementares, não novos caminhos básicos. Para induzir P5 no método processar original, usa-se uma subclasse de teste que sobrescreve calcularAcrescimo para retornar NaN (test double); o total vira NaN e a comparação é falsa. Não há caminho P5 conhecido com entradas normais da implementação base: NaN nos preços é ignorado e Infinity permanece Infinity. O caminho é estrutural e sua execução com double deve ser documentada separadamente, sem alegar cobertura da implementação original do cálculo.

## Matriz planejada

Convenção: instância nova em todos os casos, salvo indicação contrária. Para processar, entradas na ordem preços, pagamento, VIP, parcelas; resultado no formato retorno/ultimoTotal. Esperado descreve comportamento desejável (validação de entradas inválidas é proposta de melhoria, não requisito explícito do legado). Observações e evidências pendentes da etapa 3. Valores monetários comparados com tolerância.

| ID | Método/caminho | Entrada | Pré-condição | Esperado | Previsão do legado | Observado / situação / evidência |
|---|---|---|---|---|---|---|
| CT01 | cálculo C1 | PIX,100,1 | nova | 0 | 0 | Pendente |
| CT02 | cálculo C2 | CREDITO,100,2 | nova | 8 | 8 | Pendente |
| CT03 | cálculo C3 | CREDITO,100,1 | nova | 3 | 3 | Pendente |
| CT04 | cálculo C4 | BOLETO,100,1 | nova | rejeitar | 0 | Pendente |
| CT05 | cálculo C5 | null,100,1 | nova | rejeitar explicitamente | NullPointerException | Pendente |
| CT06 | processar P1/C1 | [],PIX,false,1 | nova | rejeitar | true/0 | Pendente |
| CT07 | processar P2/C1 | [50],PIX,false,1 | nova | true/50 | true/50 | Pendente |
| CT08 | processar P3/C1 | [-10],PIX,false,1 | nova | rejeitar | true/0 | Pendente |
| CT09 | processar P4/C1 | [120],PIX,true,1 | nova | true/108 | true/108 | Pendente |
| CT10 | processar P2/C2 | [100],CREDITO,false,2 | nova | true/108 | true/108 | Pendente |
| CT11 | processar P2/C3 | [100],CREDITO,false,1 | nova | true/103 | true/103 | Pendente |
| CT12 | processar P6 | null,PIX,false,1 | pedido anterior PIX [150] aprovado | rejeitar, sem aprovação residual | true/150 | Pendente |
| CT13 | processar P7/C5 | [],null,false,1 | nova | rejeitar | false/0 | Pendente |
| CT14 | processar laço múltiplo/C1 | [10,20,30],PIX,false,1 | nova | true/60 | true/60 | Pendente |
| CT15 | processar P8/C1 | [],PIX,true,1 | nova | rejeitar | true/0 | Pendente |
| CT16 | processar limite VIP | [100],PIX,true,1 | nova | true/100 | true/100 | Pendente |
| CT17 | processar P5 | [50],PIX,false,1 | subclasse de teste retorna NaN no cálculo | rejeitar | false/0 | Pendente |
| CT18 | processar valor infinito | [Infinity],PIX,false,1 | nova | rejeitar | true/Infinity | Pendente |
| CT19 | cálculo parcelas inválidas | CREDITO,100,0 | nova | rejeitar | 3 | Pendente |
| CT20 | processar integração C4 | [100],BOLETO,false,1 | nova | rejeitar | true/100 | Pendente |
| CT21 | processar integração desconto/crédito | [200],CREDITO,true,2 | nova | true/194.40 | true/194.40 | Pendente |
| CT22 | processar NaN | [NaN],PIX,false,1 | nova | rejeitar | true/0 | Pendente |

Não há recursos externos neste cenário. O double do CT17 permite testar a decisão de total inválido sem modificar a implementação de processar. As exceções nulas são diretamente induzíveis. A versão revisada, testes, evidências, comparação e conclusão serão acrescentados após a execução.
