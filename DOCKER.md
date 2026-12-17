# Rodando o NoBugs com Docker

## Pré-requisito
Docker instalado (no Windows, o Docker Desktop).

## 1. Criar o arquivo de senha
Na pasta `web/`:
```bash
cp .env.example .env
```
Abra o `.env` e troque a senha inicial (mínimo de 8 caracteres).

## 2. Subir o sistema
```bash
docker compose up --build
```
Depois abra `http://localhost:8080`.

Para parar: `Ctrl + C`, ou `docker compose down` (os dados continuam no volume).

## 3. Entrar como administrador
Login: `admin`. Senha: a que está no `.env`.

## Dados
Os dados ficam no volume `nobugs-dados`. Para apagar tudo e começar do zero:
```bash
docker compose down -v
```

## Sem o Compose
```bash
docker build -t nobugs .
docker run -p 8080:8080 -e NOBUGS_SENHA_INICIAL="sua-senha-aqui" -v nobugs-dados:/app/data nobugs
```

## Verificar se está no ar
Acesse `http://localhost:8080/saude`. Deve responder `{"status":"ok"}`.
