# Simulador de Algoritmos de Substituicao de Paginas

**Disciplina:** Projeto de Sistemas Operacionais  
**Curso:** Ciencia da Computacao - UNIFOR  
**Aluno 1:** Vitor Vargas  
**Aluno 2:** Nome do colega  
**Link do GitHub:** `COLE_AQUI_O_LINK_DO_REPOSITORIO`

## 1. Descricao do projeto

Este projeto implementa um simulador em Java para comparar algoritmos de substituicao de paginas em memoria virtual. O objetivo e receber uma cadeia de paginas representada por numeros inteiros e calcular quantas faltas de pagina ocorrem em cada algoritmo.

A simulacao utiliza quatro algoritmos:

1. FIFO (First In, First Out)
2. LRU (Least Recently Used)
3. Relogio (Clock / Segunda Chance)
4. Otimo (Optimal)

O sistema possui interface grafica desenvolvida com Swing. A tela permite informar a sequencia de paginas, escolher a quantidade de quadros de memoria e visualizar os resultados em texto e em grafico comparativo.

## 2. Como executar

### Requisitos

- Java JDK 17 ou superior instalado.
- Terminal, prompt de comando ou uma IDE Java, como IntelliJ IDEA, Eclipse ou VS Code.

### Execucao pelo terminal

Entre na pasta do projeto e execute:

```bash
javac src/PageReplacementSimulator.java
java -cp src PageReplacementSimulator
```

### Execucao por IDE

1. Abra o projeto na IDE.
2. Localize o arquivo `src/PageReplacementSimulator.java`.
3. Execute o metodo `main`.

## 3. Como usar o simulador

1. No campo de entrada, informe a cadeia de paginas. Exemplo:

```text
7 0 1 2 0 3 0 4 2 3 0 3 2
```

2. Informe a quantidade de quadros/molduras de memoria. Exemplo:

```text
3
```

3. Clique em **Executar simulacao**.
4. O programa exibira:
   - Quantidade de faltas de pagina no FIFO;
   - Quantidade de faltas de pagina no LRU;
   - Quantidade de faltas de pagina no Relogio;
   - Quantidade de faltas de pagina no Otimo;
   - Um grafico de barras comparando os resultados.

## 4. Explicacao dos algoritmos

### FIFO

Os resultados podem variar dependendo da sequencia de paginas utilizada e da quantidade de quadros de memoria.

### LRU

O LRU remove a pagina que esta ha mais tempo sem ser utilizada. Ele tende a ser mais eficiente que o FIFO, pois considera o historico recente de uso das paginas.

### Relogio

O algoritmo do Relogio, tambem chamado de Segunda Chance, usa um ponteiro circular e bits de referencia. Quando uma pagina foi usada recentemente, ela recebe uma segunda chance; caso contrario, pode ser substituida.

### Otimo

O algoritmo Otimo substitui a pagina que sera usada mais tarde no futuro. Ele normalmente produz o menor numero de faltas, mas nao e pratico em sistemas reais porque exige conhecer a sequencia futura de acessos.

## 4.1 Interface do simulador

### Exemplo de execucao

Entrada utilizada:

Sequencia:
7 0 1 2 0 3 0 4 2 3 0 3 2

Quadros de memoria:
3

### Resultado obtido

![Simulador](docs/examples/2.png)

## 5. Analise dos resultados

Com a sequencia de teste:

```text
7 0 1 2 0 3 0 4 2 3 0 3 2
```

E com 3 quadros de memoria, os resultados esperados sao:

| Algoritmo | Faltas de pagina |
|---|---:|
| FIFO | 10 |
| LRU | 9 |
| Relogio | 9 |
| Otimo | 7 |

A analise mostra que o algoritmo Otimo possui o melhor desempenho para essa sequencia, pois conhece os proximos acessos e consegue escolher a melhor pagina a ser removida. Entretanto, por nao ser aplicavel de forma realista, ele serve como referencia para avaliar os demais algoritmos. O LRU e o Relogio apresentam bom desempenho, pois consideram o uso recente das paginas. O FIFO, apesar de simples, pode apresentar mais faltas por nao considerar frequencia nem recencia.

## 6. Estrutura do projeto

```text
page-replacement-simulator/
├── README.md
├── src/
│   └── PageReplacementSimulator.java
└── docs/
    └── relatorio_simulador_substituicao_paginas.pdf
```

## 7. Tecnologias utilizadas

- Java
- Swing
- Estruturas de dados da biblioteca Java Collections

## 8. Conclusao

O simulador permite visualizar de forma pratica como diferentes algoritmos de substituicao de paginas influenciam o desempenho da memoria virtual. A comparacao evidencia que algoritmos mais inteligentes, como LRU, Relogio e Otimo, tendem a reduzir a quantidade de faltas de pagina em relacao a estrategias mais simples como FIFO.
