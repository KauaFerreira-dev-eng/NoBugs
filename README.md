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
![Docker](https://img.shields.io/badge/Docker-3A86FF?style=for-the-badge&logo=docker&logoColor=white)
![UEPB](https://img.shields.io/badge/UEPB-2026.2-6A4C93?style=for-the-badge&logoColor=white)

</div>

<!-- Onda Separadora Azul Royal -->
<img src="https://capsule-render.vercel.app/api?type=wave&color=0:2575FC,50:3A86FF,100:6A4C93&height=65&animation=twinkling" width="100%" />

# NoBugs — Cidade Ouve

Sistema web para moradores registrarem problemas de infraestrutura urbana (buraco na rua, iluminação, lixo, esgoto) e acompanharem se foram resolvidos, com estatísticas por bairro e categoria para os órgãos públicos.

**Aplicação no ar:** [https://nobugs-production.up.railway.app](https://nobugs-production.up.railway.app)

## O problema

Nas cidades, os moradores enfrentam buracos nas vias, iluminação pública com defeito, lixo acumulado e problemas de saneamento. Hoje, para avisar o poder público, recorrem a ouvidorias, ligações, atendimentos presenciais ou grupos de mensagens, e quase nunca conseguem saber se o pedido foi recebido, analisado ou ignorado. Sem esse retorno, o morador perde a confiança, e os órgãos não têm dados organizados para decidir onde agir primeiro.

## O que o sistema faz

- Permite que o morador registre uma ocorrência, com tipo de problema, descrição, localização e foto
- Captura a localização do morador e identifica o bairro
- Classifica cada ocorrência por categoria e por nível de risco
- Mostra o status da solicitação: registrado, em análise, em andamento ou resolvido
- Permite que o órgão responsável avance o status, com histórico de cada mudança
- Notifica o morador quando o status muda (veja abaixo)
- Oferece aos órgãos públicos um painel de estatísticas por bairro, categoria e status

### Notificações ao morador

- **Aviso:** quando o status muda, o morador recebe um aviso com o protocolo da ocorrência e o novo status
- **Contador:** os avisos não lidos aparecem no cabeçalho, no botão "Avisos"
- **Leitura:** ao abrir um aviso, ele é marcado como lido e o contador diminui
- **Falha:** se o aviso não puder ser salvo, o status continua atualizado e o erro fica registrado no log do servidor, sem detalhes para o morador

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

- Java 25 e Spring Boot (Spring Security com sessão e senha em BCrypt)
- Wrapper Maven
- Banco de dados relacional: H2 em arquivo (os scripts SQL também funcionam no PostgreSQL)
- HTML, CSS e JavaScript sem framework de front-end
- Docker e Docker Compose
- Railway para a publicação
- Git e GitHub para o código, Trello para o planejamento, VS Code como ambiente

## Como executar

### Opção 1: com Docker (recomendada)

Pré-requisito: Docker Desktop instalado e aberto.

```bash
git clone https://github.com/KauaFerreira-dev-eng/NoBugs.git
cd NoBugs/web
```

Crie o arquivo `.env` dentro da pasta `web`, com uma linha (senha de 8 ou mais caracteres):

```text
NOBUGS_SENHA_INICIAL=troque-por-uma-senha
```

Depois, suba o sistema:

```bash
docker compose up --build
```

Com a aplicação no ar, abra `http://localhost:8080`. Para conferir, acesse `http://localhost:8080/saude`, que responde `{"status":"ok"}`. Mais detalhes em [`DOCKER.md`](DOCKER.md).

O login inicial de administrador é `admin`, com a senha do `.env`. Os órgãos (`obras`, `limpeza_urbana`, `iluminacao_publica`, `saneamento`, `triagem`) usam a mesma senha. O arquivo `.env` guarda a senha e **não deve ser enviado ao GitHub**.

### Opção 2: sem Docker

Pré-requisito: JDK 25 instalado.

```bash
git clone https://github.com/KauaFerreira-dev-eng/NoBugs.git
cd NoBugs/web
./mvnw spring-boot:run
```

Em Windows, use `mvnw.cmd spring-boot:run`. Defina antes a variável `NOBUGS_SENHA_INICIAL`, senão os usuários administrador e dos órgãos não são criados. Com a aplicação no ar, abra `http://localhost:8080` no navegador.

### Banco de dados

O banco H2 é gravado em `web/data` (ou no volume `nobugs-dados`, no Docker), então os dados continuam depois de desligar o sistema. Para criar o banco do zero com dados de teste (todos fictícios), execute em ordem os scripts da pasta `db`: `01_schema.sql` e depois `02_carga.sql`.

O console do H2 vem desligado por segurança. Para ligá-lo apenas na sua máquina, siga os comentários "CONSOLE DO H2" no `SecurityConfig.java` e no `application.properties`, e não envie isso ligado ao GitHub.

## Publicação

A aplicação está publicada na Railway, construída a partir do `Dockerfile` da pasta `web`.

- **Diretório raiz do serviço:** `/web`
- **Variável `NOBUGS_SENHA_INICIAL`:** senha inicial do administrador e dos órgãos
- **Variável `JAVA_TOOL_OPTIONS`:** `-Xmx256m`, para limitar a memória do Java
- **Volume** montado em `/app/data`, onde fica o banco. Sem ele, os dados se perdem a cada reinício ou novo deploy
- **Porta:** `server.port=${PORT:8080}`, para respeitar a porta informada pela plataforma

## Estrutura do repositório

```text
README.md        o que é o projeto e quem faz parte
DOCKER.md        como rodar o sistema com Docker
/doc             requisitos, modelagem e relatórios
/web             código do sistema (Dockerfile e docker-compose.yml ficam aqui)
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
