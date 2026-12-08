# InventarioTI

API de inventário de equipamentos feita com Java 21, Spring Boot 4.2.0, Spring Data JPA e PostgreSQL.

## Pré-requisitos

- Docker Desktop com Docker Compose v2.
- JDK 21 e Maven Wrapper para gerar o JAR localmente.

## Executar com Docker Compose

1. Copie `.env.example` para `.env` e ajuste usuário e senha para valores próprios. O `.env` é ignorado pelo Git.
2. Gere o JAR Spring Boot:

   ```powershell
   .\mvnw.cmd clean package
   ```

3. Construa a imagem e inicie a API e o PostgreSQL:

   ```powershell
   docker compose up --build -d
   ```

O `Dockerfile` usa uma imagem Java 21 JRE enxuta, copia o JAR empacotado pelo Maven e inicia a aplicação como usuário sem privilégios. O `compose.yaml` inicia dois serviços: `api` e `db`. A API usa `db` como host PostgreSQL e espera o healthcheck do banco passar antes de iniciar. A porta da API é 8080 e a do banco é 5432 por padrão; ambas podem ser ajustadas no `.env`.

## Configuração do banco

As propriedades `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME` e `DB_PASSWORD` são variáveis de ambiente. Fora do Docker, a aplicação usa `localhost:5432` e os valores padrão definidos em `application.properties`. No Compose, o host é `db`, e as credenciais compartilhadas com o PostgreSQL vêm do `.env` ou dos valores de exemplo.

Não versione o arquivo `.env` nem use credenciais reais em arquivos rastreados pelo Git.

## Verificação e uso

```powershell
docker compose ps
docker compose logs -f
```

O Actuator de saúde fica em [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health). Os endpoints CRUD de equipamentos estão em `/equipamentos`:

| Método | Caminho | Operação |
| --- | --- | --- |
| `GET` | `/equipamentos` | Lista equipamentos |
| `GET` | `/equipamentos/{id}` | Consulta equipamento |
| `POST` | `/equipamentos` | Cadastra equipamento |
| `PUT` | `/equipamentos/{id}` | Atualiza equipamento |
| `DELETE` | `/equipamentos/{id}` | Remove equipamento |

Exemplo de criação com os campos obrigatórios de `Equipamento`:

```powershell
curl.exe -X POST http://localhost:8080/equipamentos -H "Content-Type: application/json" -d '{"nome":"Notebook","tipo":"Computador","numeroSerie":"INV-001","status":"ESTOQUE","dataAquisicao":"2026-12-08"}'
```

Os valores aceitos para `status` são `EM_USO`, `ESTOQUE` e `MANUTENCAO`.

## Persistência e encerramento

O serviço PostgreSQL grava em um volume nomeado `postgres_data`, que permanece após a remoção dos containers. Para verificar a persistência, cadastre um equipamento, execute `docker compose down` e depois `docker compose up -d`; consulte novamente `GET /equipamentos`.

Para parar e remover os containers sem apagar os dados:

```powershell
docker compose down
```

Não use `docker compose down -v` se quiser preservar o volume.
