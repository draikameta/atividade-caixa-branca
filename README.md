# Atividade de caixa branca — Cenário 3

Análise da classe Java `ProcessadorPedidos`, responsável por somar preços, aplicar desconto VIP e calcular acréscimos de pagamento. A análise estática está na aba CAIXA BRANCA (ESTÁTICO) de `PLANO_DE_TESTE.xlsx`. Este relatório registra as etapas de análise, modelagem, revisão e execução de testes.

## Código original

Transcrito do print do enunciado, preservando a numeração de linhas. Para compilar: `javac -d build/original original/ProcessadorPedidos.java`. Requer JDK. A compilação e os testes foram executados com JDK 21.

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

## Matriz de testes e resultados

Convenção: instância nova em todos os casos, salvo indicação contrária. Para processar, entradas na ordem preços, pagamento, VIP, parcelas; resultado no formato retorno/ultimoTotal. Esperado descreve comportamento desejável (validação de entradas inválidas é proposta de melhoria, não requisito explícito do legado). Observações obtidas por execução real. Os IDs remetem às linhas dos logs em `evidencias/testes-original.txt` e `evidencias/testes-revisado.txt`. Valores monetários comparados com tolerância.

| ID | Método/caminho | Entrada | Pré-condição | Esperado | Previsão do legado | Observado e situação (original ; revisado) |
|---|---|---|---|---|---|---|
| CT01 | cálculo C1 | PIX,100,1 | nova | 0 | 0 | 0.0 / PASSOU ; 0.0 / PASSOU |
| CT02 | cálculo C2 | CREDITO,100,2 | nova | 8 | 8 | 8.0 / PASSOU ; 8.0 / PASSOU |
| CT03 | cálculo C3 | CREDITO,100,1 | nova | 3 | 3 | 3.0 / PASSOU ; 3.0 / PASSOU |
| CT04 | cálculo C4 | BOLETO,100,1 | nova | rejeitar | 0 | 0.0 / FALHOU ; IllegalArgumentException / PASSOU |
| CT05 | cálculo C5 | null,100,1 | nova | rejeitar explicitamente | NullPointerException | NullPointerException / FALHOU ; IllegalArgumentException / PASSOU |
| CT06 | processar P1/C1 | [],PIX,false,1 | nova | rejeitar | true/0 | true/0.0 / FALHOU ; IllegalArgumentException/0.0 / PASSOU |
| CT07 | processar P2/C1 | [50],PIX,false,1 | nova | true/50 | true/50 | true/50.0 / PASSOU ; true/50.0 / PASSOU |
| CT08 | processar P3/C1 | [-10],PIX,false,1 | nova | rejeitar | true/0 | true/0.0 / FALHOU ; IllegalArgumentException/0.0 / PASSOU |
| CT09 | processar P4/C1 | [120],PIX,true,1 | nova | true/108 | true/108 | true/108.0 / PASSOU ; true/108.0 / PASSOU |
| CT10 | processar P2/C2 | [100],CREDITO,false,2 | nova | true/108 | true/108 | true/108.0 / PASSOU ; true/108.0 / PASSOU |
| CT11 | processar P2/C3 | [100],CREDITO,false,1 | nova | true/103 | true/103 | true/103.0 / PASSOU ; true/103.0 / PASSOU |
| CT12 | processar P6 | null,PIX,false,1 | pedido anterior PIX [150] aprovado | rejeitar, sem aprovação residual | true/150 | true/150.0 / FALHOU ; IllegalArgumentException/0.0 / PASSOU |
| CT13 | processar P7/C5 | [],null,false,1 | nova | rejeitar | false/0 | false/0.0 / PASSOU ; IllegalArgumentException/0.0 / PASSOU |
| CT14 | processar laço múltiplo/C1 | [10,20,30],PIX,false,1 | nova | true/60 | true/60 | true/60.0 / PASSOU ; true/60.0 / PASSOU |
| CT15 | processar P8/C1 | [],PIX,true,1 | nova | rejeitar | true/0 | true/0.0 / FALHOU ; IllegalArgumentException/0.0 / PASSOU |
| CT16 | processar limite VIP | [100],PIX,true,1 | nova | true/100 | true/100 | true/100.0 / PASSOU ; true/100.0 / PASSOU |
| CT17 | processar P5 | [50],PIX,false,1 | subclasse de teste retorna NaN no cálculo | rejeitar | false/0 | false/0.0 / PASSOU ; IllegalArgumentException/0.0 / PASSOU |
| CT18 | processar valor infinito | [Infinity],PIX,false,1 | nova | rejeitar | true/Infinity | true/Infinity / FALHOU ; IllegalArgumentException/0.0 / PASSOU |
| CT19 | cálculo parcelas inválidas | CREDITO,100,0 | nova | rejeitar | 3 | 3.0 / FALHOU ; IllegalArgumentException / PASSOU |
| CT20 | processar integração C4 | [100],BOLETO,false,1 | nova | rejeitar | true/100 | true/100.0 / FALHOU ; IllegalArgumentException/0.0 / PASSOU |
| CT21 | processar integração desconto/crédito | [200],CREDITO,true,2 | nova | true/194.40 | true/194.40 | true/194.4 / PASSOU ; true/194.4 / PASSOU |
| CT22 | processar NaN | [NaN],PIX,false,1 | nova | rejeitar | true/0 | true/0.0 / FALHOU ; IllegalArgumentException/0.0 / PASSOU |
| CT23 | P2 até chamada / C5 | [100],null,false,1 | nova | rejeitar | false/0 | false/0.0 / PASSOU ; IllegalArgumentException/0.0 / PASSOU |
| CT24 | laço múltiplo / C1 | [0.1,0.2],PIX,false,1 | nova | true/0.30 | true/0.30000000000000004 | true/0.30000000000000004 / PASSOU ; true/0.3 / PASSOU |
| CT25 | P2/C1 | [100],PIX,false,2 | nova | rejeitar | true/100 | true/100.0 / FALHOU ; IllegalArgumentException/0.0 / PASSOU |
| CT26 | laço múltiplo/C1 | [100,-20],PIX,false,1 | nova | rejeitar | true/100 | true/100.0 / FALHOU ; IllegalArgumentException/0.0 / PASSOU |
| CT27 | laço múltiplo/C1 | [MAX_VALUE,MAX_VALUE],PIX,false,1 | nova | rejeitar | true/Infinity | true/Infinity / FALHOU ; IllegalArgumentException/0.0 / PASSOU |

Não há recursos externos neste cenário. O double do CT17 permite testar a decisão de total inválido sem modificar a implementação de processar. As exceções nulas são diretamente induzíveis.

## Instruções de execução

Requer JDK 21 (javac e java no PATH). Abra um terminal na raiz do repositório. Compile as versões separadamente, pois possuem a mesma classe sem pacote. Os comandos abaixo funcionam em PowerShell e em shells Unix.

```sh
javac -encoding UTF-8 -d build/original original/ProcessadorPedidos.java testes/TestesPedidos.java
java -cp build/original TestesPedidos
javac -encoding UTF-8 -d build/revisado revisado/ProcessadorPedidos.java testes/TestesPedidos.java
java -cp build/revisado TestesPedidos
```

A suíte é um programa Java independente, sem bibliotecas externas. A execução original retorna código 1 porque há falhas; a revisada retorna 0. Não use `&&` entre a execução do original e a compilação do revisado, pois a falha esperada interromperia a sequência. O programa testa ambas as APIs; não há aplicação gráfica ou método main na classe de produção.

Critérios: valores válidos devem ser aprovados e corresponder ao total esperado com tolerância absoluta de 0,000001. Para cálculo inválido exige-se IllegalArgumentException; para pedido inválido aceita-se false/0 ou IllegalArgumentException com total zerado. O teste CT17 usa um double (subclasse) nas duas versões. Os resultados não representam cobertura automatizada instrumentada: a cobertura dos caminhos originais é mapeada manualmente pelos dados e pela topologia.

## Correções e comparação

| Aspecto | Original | Revisado |
|---|---|---|
| Estado | aprovação anterior pode sobreviver a erro | total reiniciado antes da validação, aprovação retornada apenas ao concluir |
| Erros | catch genérico vazio | IllegalArgumentException com mensagem; falhas inesperadas propagadas |
| Preços | negativos e NaN ignorados; infinito aceito | rejeição de valores negativos e não finitos |
| Pedido | aceita vetor vazio | exige vetor não nulo e não vazio |
| Pagamento | default sem taxa | somente PIX e CREDITO |
| Parcelas | zero/negativas aceitas | positivas; PIX exige uma parcela |
| Dinheiro | aritmética binária double | BigDecimal internamente, arredondamento HALF_UP em centavos |
| Organização | percentuais literais e responsabilidades misturadas | constantes, funções auxiliares e documentação |

As restrições de entrada e arredondamento são decisões de melhoria propostas nesta atividade, não exigências explícitas de negócio do enunciado. Mantêm-se as taxas e o limite VIP originais. O desconto é aplicado antes da taxa; o subtotal após desconto e a taxa são arredondados separadamente. O código revisado preserva as assinaturas públicas para reutilizar os testes. A API ainda recebe e devolve double, portanto conversões podem perder precisão para valores extremos; uma API financeira integralmente BigDecimal seria preferível. Não se garante segurança de acesso concorrente à mesma instância. Não há JDBC, arquivos externos ou credenciais no cenário.

A estrutura de controle mudou: retirou-se o catch vazio e a decisão de aprovação residual, mas foram adicionadas validações e funções auxiliares. Os valores V(G)=5 e V(G)=8 correspondem exclusivamente ao original, não são atribuídos ao revisado. Não foi realizado novo cálculo formal para a versão revisada, conforme permitido pelo enunciado.

## Evidências e conclusão

Execução efetiva em ambiente Linux com OpenJDK 21.0.12.1: original 14/27 passaram e 13 falharam; revisado 27/27 passaram. Os mesmos resultados foram reproduzidos localmente no Windows, pelo terminal PowerShell do VS Code. Os logs em `evidencias/` correspondem à reprodução local. CT12 comprova aprovação residual (true/150 no original e IllegalArgumentException/0 no revisado); CT18 e CT27 comprovam rejeição de infinito e estouro; CT24 mostra a diferença de representação decimal, embora ambas as versões passem pela tolerância. CT13 e CT23 passam pelo critério de rejeição mesmo no original, mas o legado não explica o motivo. Os testes não garantem ausência de outros defeitos. Não há dependências externas a simular, exceto o retorno artificial do cálculo em CT17 para induzir o caminho estrutural P5.

Conclui-se que a revisão melhora a confiabilidade, a legibilidade e a validação de entradas, preservando o funcionamento nominal verificado pelos testes. Referências: enunciado e código-base fornecidos pelo docente; API Java (BigDecimal, RoundingMode, Double); Graphviz para geração dos grafos.

### Capturas da execução dos testes

**Código original — 14 testes aprovados e 13 falhas**

![Execução do código original](evidencias/teste-original.png)

**Código revisado — 27 testes aprovados e nenhuma falha**

![Execução do código revisado](evidencias/teste-revisado.png)