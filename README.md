
<div align="center">

<!-- Topo com Ondas Vibrantes em Laranja & Coral -->
<img src="https://capsule-render.vercel.app/api?type=waving&color=0:FF7B39,50:FF595E,100:FF4D6D&height=190&section=header&text=NoBugs%20—%20Cidade%20Ouve&fontSize=42&fontColor=FFFFFF&animation=twinkling&fontAlignY=38" width="100%" />

<!-- Texto Digitando em Azul Vibrante -->
<a href="https://github.com/KauaFerreira-dev-eng/NoBugs">
  <img src="https://readme-typing-svg.demolab.com?font=Poppins&weight=700&size=18&duration=3000&pause=1000&color=2575FC&center=true&vCenter=true&width=680&lines=Zeladoria+Urbana+e+Participa%C3%A7%C3%A3o+Cidad%C3%A3;Registre+ocorr%C3%AAncias+e+acompanhe+em+tempo+real;Estat%C3%ADsticas+por+bairro+e+categoria+para+%C3%B3rg%C3%A3os+p%C3%BAblicos" alt="Typing SVG" />
</a>

<br/><br/>

<!-- Badges Coloridos no Estilo das Esferas e Blocos do Layout -->
![Java](https://img.shields.io/badge/Java-25-FF7B39?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-8AC926?style=for-the-badge&logo=springboot&logoColor=white)
![Banco](https://img.shields.io/badge/Banco-H2_%7C_PostgreSQL-2575FC?style=for-the-badge&logo=postgresql&logoColor=white)
![Front-end](https://img.shields.io/badge/HTML_%7C_CSS_%7C_JS-FFCA3A?style=for-the-badge&logo=javascript&logoColor=2B2D42)
![UEPB](https://img.shields.io/badge/UEPB-2026.2-6A4C93?style=for-the-badge&logoColor=white)

</div>

<!-- Onda Separadora Azul Royal -->
<img src="https://capsule-render.vercel.app/api?type=wave&color=0:2575FC,50:3A86FF,100:6A4C93&height=65&animation=twinkling" width="100%" />

# NoBugs — Cidade Ouve

Sistema web para moradores registrarem problemas de infraestrutura urbana (buraco na rua, iluminação, lixo, esgoto) e acompanharem se foram resolvidos, com estatísticas por bairro e categoria para os órgãos públicos.

## O problema

Nas cidades, os moradores enfrentam buracos nas vias, iluminação pública com defeito, lixo acumulado e problemas de saneamento. Hoje, para avisar o poder público, recorrem a ouvidorias, ligações, atendimentos presenciais ou grupos de mensagens, e quase nunca conseguem saber se o pedido foi recebido, analisado ou ignorado. Sem esse retorno, o morador perde a confiança, e os órgãos não têm dados organizados para decidir onde agir primeiro.

## O que o sistema faz

- Permite que o morador registre uma ocorrência, com tipo de problema, descrição, localização e foto
- Capturar a localização do morador e identificar o bairro
- Classificar cada ocorrência por categoria e por nível de risco
- Mostra o status da solicitação: registrado, em análise, em andamento ou resolvido
- Notificar o morador quando o status muda
- Oferece aos órgãos públicos um painel de estatísticas por bairro, categoria e status

**O que o sistema não faz:** não realiza o reparo físico dos problemas, não se integra com os sistemas internos da prefeitura nesta versão, não cobre outras demandas públicas além da zeladoria urbana, não garante prazo de resolução e não tem aplicativo nativo (é acessado pelo navegador).

<!-- Onda Separadora Coral & Rosa -->
<img src="https://capsule-render.vercel.app/api?type=wave&color=0:FF4D6D,50:FF758F,100:FFCA3A&height=65&animation=twinkling" width="100%" />

## Equipe

| Nome | GitHub |
| :--- | :--- |
| Janaína Gabrielly Barbosa Farias | [@janaina-exe](https://github.com/janaina-exe) |
| José Luann de Lira Fidelis | [@luannlira](https://github.com/luannlira) |
| Karla Geovana Gomes Trajano | [@Geovanatrajano](https://github.com/Geovanatrajano) |
| Kauã Ferreira | [@KauaFerreira-dev-eng](https://github.com/KauaFerreira-dev-eng) |

## Tecnologias

- Java 25 e Spring Boot
- Wrapper Maven
- Banco de dados relacional: H2 no desenvolvimento (os scripts SQL também funcionam no PostgreSQL)
- HTML, CSS e JavaScript sem front-end
- Git e GitHub para o código, Trello para o planejamento, VS Code como ambiente

## Como executar

Pré-requisito: JDK 25 instalado.

```bash
git clone [https://github.com/KauaFerreira-dev-eng/NoBugs.git](https://github.com/KauaFerreira-dev-eng/NoBugs.git)
cd NoBugs/web
./mvnw spring-boot:run

```

Em Windows, use `mvnw.cmd spring-boot:run`. Com a aplicação no ar, abra `http://localhost:8080` no navegador.

Para criar o banco do zero com dados de teste (todos fictícios), execute em ordem os scripts da pasta `db`: `01_schema.sql` e depois `02_carga.sql`.

## Estrutura do repositório

```text
README.md        o que é o projeto e quem faz parte
USO-DE-IA.md     registro do uso de ferramentas de IA
/doc             requisitos, modelagem e relatórios
/web             código do sistema
/db              scripts do banco de dados
/equipe          contrato de equipe e diários de bordo

```

## Documentação

Na pasta `/doc`: a proposta do projeto (`proposta.pdf`), o relatório parcial 1 com problema e requisitos (`relatorio-parcial-1.pdf`), o modelo lógico do banco (`modelo.png`) e o documento de decisões do modelo de dados (`decisoes.md`).

O uso de IA generativa no projeto está declarado em `USO-DE-IA.md`.

## Planejamento

Quadro do projeto no Trello: [https://trello.com/b/SqtXnjiq/nobugs](https://trello.com/b/SqtXnjiq/nobugs)

## Disciplina

Projeto Integrador e Prática Profissional II e III — 2026.2

Tecnologia em Análise e Desenvolvimento de Sistemas — UEPB
