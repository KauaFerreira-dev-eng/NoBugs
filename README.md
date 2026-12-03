# NoBugs — Cidade Ouve

Sistema web para moradores registrarem problemas de infraestrutura urbana (buraco na rua, iluminação, lixo, esgoto) e acompanharem se foram resolvidos, com estatísticas por bairro e categoria para os órgãos públicos.

## O problema

Nas cidades, os moradores enfrentam buracos nas vias, iluminação pública com defeito, lixo acumulado e problemas de saneamento. Hoje, para avisar o poder público, recorrem a ouvidorias, ligações, atendimentos presenciais ou grupos de mensagens, e quase nunca conseguem saber se o pedido foi recebido, analisado ou ignorado. Sem esse retorno, o morador perde a confiança, e os órgãos não têm dados organizados para decidir onde agir primeiro.

## O que o sistema faz

- Permite que o morador registre uma ocorrência, com tipo de problema, descrição, localização e foto
- Captura a localização do morador e identifica o bairro
- Classifica cada ocorrência por categoria e por nível de risco
- Mostra o status da solicitação: registrada, em análise, em andamento ou resolvida
- Notifica o morador quando o status muda
- Oferece aos órgãos públicos um painel de estatísticas por bairro, categoria e status

**O que o sistema não faz:** não realiza o reparo físico dos problemas, não integra com os sistemas internos da prefeitura nesta versão, não cobre outras demandas públicas além da zeladoria urbana, não garante prazo de resolução e não tem aplicativo nativo (é acessado pelo navegador).

## Equipe

| Nome | GitHub |
|---|---|
| Janaina Gabrielly Barbosa Farias | [@janaina-exe](https://github.com/janaina-exe) |
| José Luann de Lira Fidelis | [@luannlira](https://github.com/luannlira) |
| Karla Geovana Gomes Trajano | [@Geovanatrajano](https://github.com/Geovanatrajano) |
| Kauã Ferreira | [@KauaFerreira-dev-eng](https://github.com/KauaFerreira-dev-eng) |

## Tecnologias

- Java 25 e Spring Boot
- Maven Wrapper
- Banco de dados relacional: H2 no desenvolvimento (os scripts SQL também funcionam no PostgreSQL)
- HTML, CSS e JavaScript no front-end
- Git e GitHub para o código, Trello para o planejamento, VS Code como ambiente

## Como executar

Pré-requisito: JDK 25 instalado.

```bash
git clone https://github.com/KauaFerreira-dev-eng/NoBugs.git
cd NoBugs
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`. Com a aplicação no ar, abra `http://localhost:8080` no navegador.

Para criar o banco do zero com dados de teste (todos fictícios), execute em ordem os scripts da pasta `db`: `01_schema.sql` e depois `02_carga.sql`.

## Estrutura do repositório

```
README.md        o que é o projeto e quem faz parte
USO-DE-IA.md     registro do uso de ferramentas de IA
/docs            requisitos, modelagem e relatórios
/src             código do sistema
/db              scripts do banco de dados
/equipe          contrato de equipe e diários de bordo
```

## Documentação

Na pasta `/docs`: a proposta do projeto (`proposta.pdf`), o relatório parcial 1 com problema e requisitos (`relatorio-parcial-1.pdf`), o modelo lógico do banco (`modelo.png`) e o documento de decisões do modelo de dados (`decisoes.md`).

O uso de IA generativa no projeto está declarado em `USO-DE-IA.md`.

## Planejamento

Quadro do projeto no Trello: <https://trello.com/b/SqtXnjiq/nobugs>

## Disciplina

Projeto Integrador e Prática Profissional II e III — 2026.2
Tecnologia em Análise e Desenvolvimento de Sistemas — UEPB
