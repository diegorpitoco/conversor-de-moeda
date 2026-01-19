# Conversor de Moeda (Console)

Projeto simples em Java que consulta a ExchangeRate-API e faz conversoes de moedas pelo console.

## O que eu usei

- Java 17 ou superior
- Maven
- Chave da API da ExchangeRate-API

## Como executar no terminal (PowerShell)

```powershell
mvn -q compile
mvn -q exec:java
```

## Chave da API

- Crie um arquivo `api-key.txt` na raiz do projeto (mesma pasta do `pom.xml`).
- Coloque apenas a sua chave dentro do arquivo.
- O arquivo ja esta no `.gitignore`, entao nao sera enviado para o GitHub.

## Opcoes do menu

- USD -> BRL
- BRL -> USD
- USD -> ARS
- USD -> COP
- BRL -> CLP
- BOB -> USD
- Ver historico

## Observacoes

- As taxas sao buscadas em tempo real pela API.
- Se a chave estiver invalida, o programa mostra o erro.
- A cada conversao, um arquivo JSON e salvo com o nome `cambio_BASE_ALVO.json`.

## Exemplo de saida (JSON)

```json
{
  "result": "success",
  "base_code": "USD",
  "target_code": "BRL",
  "conversion_rate": 5.10,
  "error_type": null
}
```
