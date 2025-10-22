# 🎬 Voteflix

O **Voteflix** é uma aplicação que permite aos usuarios a gerar e visualizar resenhas de filmes.
O projeto é dividido em dois módulos: **client** e **server**, desenvolvidos em **Java** com **Gradle**.

---

## 🧱 Estrutura do Projeto
Cada módulo possui seu próprio build Gradle e pode ser executado separadamente.

---

## 🚀 Pré-requisitos

Antes de rodar o projeto, verifique se você possui:

- **Java 17** ou superior
- **Gradle Wrapper** (já incluído no projeto)
- Permissão para executar scripts no terminal (`./gradlew`)

Para verificar a versão do Java instalada:
```bash
java -version
```

## Como rodar o Projeto


### Client
Para rodar o cliente você deve entrar no diretório **client**
```bash
cd .\client\
./gradlew build
./gradlew run
```

### Server

```bash
cd .\server\
./gradlew build
./gradlew run
```
