# AutoRent 🚘

AutoRent é um sistema distribuído para gerenciamento e locação de veículos com uma arquitetura de serviços integrados composta por um núcleo de negócio EJB/JPA, aplicação web para clientes, aplicação desktop para atendimento de balcão, API REST com importação XML/JSON, API GraphQL para consultas agregadas e mensageria assíncrona via JMS.

<img width="1517" height="866" alt="image" src="https://github.com/user-attachments/assets/506b7357-3f99-4cda-9221-75a92f522548" />

## Sobre

O projeto demonstra a aplicação prática de sistemas corporativos distribuídos em ambiente Jakarta EE e Spring Boot, mantendo toda a regra de negócio e persistência centralizada nos EJBs (`AutoRent`) enquanto múltiplos clientes e serviços de integração consomem essas funcionalidades sem duplicar lógica ou acessar o banco diretamente.

A arquitetura utiliza Session Beans (`Stateless`, `Stateful` e `Singleton`), Message-Driven Beans (`MDB`) com fila JMS no WildFly (`ActiveMQ Artemis`), API REST em `JAX-RS / Jersey` e API GraphQL em `Spring Boot`.

## Arquitetura e Fluxo de Comunicação

```mermaid
flowchart LR
    subgraph Interfaces["Interfaces e APIs"]
        Web["AutoRentWeb (JSF e CDI)"]
        Desktop["AutoRentDesktop (Java Swing)"]
        REST["AutoRentREST (JAX-RS - Porta 8888)"]
        GraphQL["AutoRentGraphQL (Spring Boot - Porta 8989)"]
    end

    subgraph Core["WildFly - AutoRentEAR"]
        EJB["AutoRent (EJBs Stateless, Stateful e Singleton)"]
        Client["AutoRentClient (Entidades JPA e Interfaces)"]
    end

    subgraph JMS["Mensageria Assincrona (JMS)"]
        Prod["NotificationProducerBean"]
        Queue["Fila AutoRentNotifications"]
        MDB["NotificationConsumerMDB"]
    end

    DB["PostgreSQL (autorent)"]

    Web -->|"EJB Local"| EJB
    Desktop -->|"EJB Remoto JNDI"| EJB
    REST -->|"EJB Remoto JNDI"| EJB
    GraphQL -->|"EJB Remoto JNDI"| EJB

    EJB -.->|"Contrato compartilhado"| Client

    EJB -->|"Publica eventos"| Prod
    Prod -->|"Envia mensagem"| Queue
    Queue -->|"Consome assincrono"| MDB
    MDB -->|"Grava historico"| DB

    EJB -->|"JPA e Hibernate"| DB
```

### Papel de Cada Serviço e Fluxo

- **Núcleo EJB (`AutoRent` + `AutoRentClient`)**: centraliza as regras de negócio, transações JTA e persistência JPA no PostgreSQL.
- **Clientes Diretos (`AutoRentWeb` e `AutoRentDesktop`)**: `AutoRentWeb` consome os EJBs localmente no mesmo EAR; `AutoRentDesktop` conecta-se remotamente via JNDI (`http-remoting://localhost:8080`).
- **Camada de Integração (`AutoRentREST` e `AutoRentGraphQL`)**: executam de forma independente e consomem os mesmos EJBs remotos via JNDI, atuando apenas como camadas de exposição, adaptação e orquestração.
- **Mensageria Assíncrona (`JMS`)**: quando um veículo retorna para `AVAILABLE` (havendo interesse cadastrado e nenhum outro disponível da mesma categoria na agência) ou quando uma locação em atraso é detectada, o produtor (`NotificationProducerBean`) publica a mensagem na fila `AutoRentNotifications` sem bloquear a operação principal, e o consumidor (`NotificationConsumerMDB`) processa e grava o histórico no banco.

## Módulos do Sistema

O projeto é dividido em sete módulos:

- **AutoRent**: Módulo EJB responsável pela regra de negócio, persistência e mensageria. Contém os Session Beans (`Stateless`, `Stateful` e `Singleton`), o produtor JMS (`NotificationProducerBean`) e o consumidor MDB (`NotificationConsumerMDB`).
- **AutoRentClient**: Biblioteca compartilhada que define o modelo de domínio (entidades JPA), interfaces remotas dos EJBs, enumerações e utilitários. É utilizada por todos os outros módulos.
- **AutoRentEAR**: Módulo corporativo (Enterprise Archive) responsável por empacotar o componente EJB (`AutoRent.jar`), a biblioteca de cliente (`AutoRentClient.jar`) e a aplicação web (`AutoRentWeb.war`) para implantação unificada no WildFly.
- **AutoRentWeb**: Aplicação web desenvolvida com Jakarta Faces (JSF) e CDI. Disponibiliza aos clientes o catálogo de veículos com filtros, cadastro de interesse por disponibilidade, fluxo de reserva/locação, painel de histórico e página de notificações.
- **AutoRentDesktop**: Aplicação desktop desenvolvida em Java Swing (Java SE) para funcionários no atendimento presencial de balcão. Conecta-se aos EJBs remotos via JNDI para gerenciar retiradas, devoluções, frota e clientes.
- **AutoRentREST**: Aplicação Java SE com `JAX-RS / Jersey` (porta `8888`) que expõe a API REST para gerenciamento de veículos, agências e locações, além do endpoint de integração e conversão de dados em lotes (`XML` e `JSON`).
- **AutoRentGraphQL**: Aplicação `Spring Boot` + `Spring for GraphQL` (porta `8989`) voltada a consultas flexíveis e agregadas da frota (incluindo dashboard em cache) e mutações pontuais de veículos.

## Funcionalidades

### Aplicação Web (Clientes)

- Consulta ao catálogo de veículos com filtros por categoria, status e agência.
- Cadastro de interesse por disponibilidade em veículos indisponíveis (*Avise-me quando disponível*), por agência e categoria.
- Cadastro dos clientes com validação de dados e criptografia.
- Autenticação e controle de sessão.
- Fluxo de reserva e locação de veículos com cálculo de diárias e inclusão de acessórios.
- Dashboard do cliente com resumo da frota, locação em andamento e reservas ativas.
- Consulta ao histórico de locações realizadas e página de **Notificações** exibindo avisos de disponibilidade e atraso.

### Aplicação Desktop (Funcionários)

- Autenticação restrita a usuários com perfil de funcionário.
- Consulta e cadastro de clientes.
- Consulta de inventário de veículos por agência.
- Alteração manual de status de veículos.
- Criação e confirmação de locações e reservas.
- Registro de retirada de veículo a partir de reserva existente.
- Registro de devolução com atualização de agência e liberação do veículo para a frota.
- Listagem de locações em andamento.

### API REST (`AutoRentREST` — Porta `8888`)

- **Veículos**: `POST /veiculos` (formulário HTML `x-www-form-urlencoded`), `GET /veiculos/{id}`, `PUT /veiculos/{id}`, `GET /veiculos` (filtros opcionais por `agencyId`, `category`, `status`).
- **Agências**: `GET /agencias`, `GET /agencias/{id}`, `GET /agencias/{id}/veiculos` (filtros opcionais por `status`, `category`).
- **Locações**: `POST /locacoes`, `GET /locacoes/{id}`, `GET /clientes/{id}/locacoes`, `PATCH /locacoes/{id}/retirada`, `PATCH /locacoes/{id}/devolucao`.
- **Importação XML/JSON (Parte 3)**: `POST /veiculos/importar` aceitando `application/json` e `application/xml`, cadastrando novos veículos como `AVAILABLE` e atualizando a agência de placas já existentes sem duplicação.

### API GraphQL (`AutoRentGraphQL` — Porta `8989`)

- **Queries**: `vehicleByLicensePlate`, `availableVehicles` (com filtro combinável `VehicleFilter`), `activeRentalsByCustomer` e `fleetDashboard` (resolvida pelo cache `IFleetStatus`).
- **Mutations**: `registerVehicle` (validando unicidade de placa e agência) e `updateVehicleStatus` (respeitando regras de transição de status).
- Interface interativa **GraphiQL** habilitada em `http://localhost:8989/graphiql`.

### Mensageria Assíncrona (`JMS`)

- **Disponibilidade (`VEICULO_DISPONIVEL`)**: publicada quando um veículo passa para `AVAILABLE`, caso não existisse outro disponível da mesma categoria na agência e haja interesse registrado.
- **Atraso na devolução (`LOCACAO_EM_ATRASO`)**: publicada ao detectar locações com `expectedReturnDate < hoje` e `returnDate IS NULL`, evitando envios repetidos.
- **Consumidor (`NotificationConsumerMDB`)**: registra as notificações na tabela `notification_history_table` e registra log no console sem alterar `Vehicle` ou `Rental`.

## Tecnologias Utilizadas

- **Java 17+** (núcleo EJB/Web/Desktop) e **Java 25/26** (`AutoRentGraphQL` / `AutoRentREST`)
- **Jakarta EE 10**: EJB (`Stateless`, `Stateful`, `Singleton`, `MDB`), JPA 3.2 / Hibernate 7, Jakarta Faces 4 (JSF), CDI e Jakarta Messaging (JMS)
- **JAX-RS / Jersey 4.0** (com Jackson e JAXB)
- **Spring Boot 4.2** + **Spring for GraphQL**
- **Java Swing**: Interface desktop
- **WildFly 27+** (perfil `standalone-full.xml` com ActiveMQ Artemis): Servidor de aplicação corporativo
- **PostgreSQL 14+**: Sistema gerenciador de banco de dados
- **Eclipse IDE for Enterprise Java and Web Developers**: Ambiente de desenvolvimento

## Estrutura do Projeto

```
auto-rent/
├── AutoRent/                    # Módulo EJB (regras de negócio e mensageria JMS)
│   └── ejbModule/
│       ├── br/autorent/
│       │   ├── messaging/       # Produtor JMS e Consumidor MDB
│       │   └── sessionbeans/    # Singletons, Stateful e Stateless
│       └── META-INF/            # persistence.xml
├── AutoRentClient/              # Interfaces remotas, entidades JPA e utilitários
│   └── src/main/java/br/autorent/
│       ├── enums/
│       ├── model/
│       ├── sessionbeans/
│       └── utils/
├── AutoRentDesktop/             # Aplicação desktop Swing (balcão)
├── AutoRentEAR/                 # Empacotador EAR (AutoRent + AutoRentClient + AutoRentWeb)
├── AutoRentWeb/                 # Aplicação web Jakarta Faces (JSF)
├── AutoRentREST/                # API REST JAX-RS + Importação XML/JSON (:8888)
├── AutoRentGraphQL/             # API GraphQL Spring Boot (:8989)
├── docs/                        # Documentação e relatórios
└── seed.sql                     # Script de população inicial do banco
```

## Configuração e Execução

### Requisitos

- Eclipse IDE for Enterprise Java and Web Developers
- WildFly 27 ou superior instalado (utilizando o arquivo de configuração **`standalone-full.xml`** para suporte ao JMS)
- PostgreSQL 14 ou superior em execução
- Plugin JBoss Tools / WildFly Server Adapter instalado no Eclipse

Todas as dependências `.jar` locais necessárias (`AutoRentClient.jar`, `jboss-client.jar`, `hibernate-core`) já estão inclusas nos diretórios `jar/` dos projetos clientes, e as dependências das APIs REST e GraphQL estão declaradas nos respectivos `pom.xml`.

---

### 1. Configuração do Banco de Dados

1. No PostgreSQL, crie o banco de dados da aplicação:
   ```sql
   CREATE DATABASE autorent;
   ```

2. No WildFly (usando **`standalone/configuration/standalone-full.xml`**), configure o driver JDBC do PostgreSQL e crie um DataSource com o nome JNDI `java:/PostgresDS` apontando para o banco `autorent`:
   ```xml
   <datasource jndi-name="java:/PostgresDS" pool-name="PostgresDS" enabled="true" use-java-context="true">
       <connection-url>jdbc:postgresql://localhost:5432/autorent</connection-url>
       <driver>postgresql</driver>
       <security>
           <user-name>postgres</user-name>
           <password>postgres</password>
       </security>
   </datasource>
   ```

---

### 2. Importação dos Projetos no Eclipse

1. Abra o Eclipse IDE for Enterprise Java and Web Developers.
2. Vá em **File → Import → General → Existing Projects into Workspace**.
3. No campo **Select root directory**, selecione a pasta raiz `auto-rent`.
4. Selecione os projetos (`AutoRent`, `AutoRentClient`, `AutoRentDesktop`, `AutoRentEAR`, `AutoRentWeb`, `AutoRentREST` e `AutoRentGraphQL`) e clique em **Finish**.

---

### 3. Deploy do Núcleo EJB e Aplicação Web (WildFly `standalone-full.xml`)

1. Na aba **Servers** do Eclipse, dê dois cliques no servidor WildFly, clique em **Runtime Environment** e selecione o arquivo de configuração **`standalone-full.xml`**.
2. Clique com o botão direito no servidor WildFly → **Add and Remove...**, adicione **AutoRentEAR** e conclua.
3. Inicie o servidor (**Start**). O Hibernate criará ou atualizará as tabelas e sequences automaticamente.
4. Acesse a aplicação web pelo navegador:
   ```
   http://localhost:8080/AutoRentWeb
   ```

---

### 4. População Inicial dos Dados

Após a primeira inicialização do WildFly (com as tabelas já criadas pelo Hibernate), execute o script `seed.sql` para cadastrar agências, veículos, acessórios, usuários e locações de teste:

```bash
psql -U postgres -d autorent -f seed.sql
```

Alternativamente, execute o conteúdo de `seed.sql` diretamente pelo pgAdmin ou DBeaver.

---

### 5. Execução dos Clientes e APIs (com o WildFly em execução)

- **Aplicação Desktop (Java SE / Swing)**:
  - No Eclipse, expanda `AutoRentDesktop` → `src/br/autorent/gui/Main.java` → **Run As → Java Application**.
- **API REST (`AutoRentREST`)**:
  - No Eclipse, expanda `AutoRentREST` → `src/br/autorent/publisher/Publisher.java` → **Run As → Java Application**.
  - Disponível em `http://localhost:8888/` (veja exemplos de requisições em `AutoRentREST/postman-prompt.md` e `AutoRentREST/samples/`).
- **API GraphQL (`AutoRentGraphQL`)**:
  - No Eclipse, expanda `AutoRentGraphQL` → `src/main/java/autorent/AutoRentGraphQL/AutoRentGraphQlApplication.java` → **Run As → Java Application** (ou Spring Boot App).
  - Endpoint em `http://localhost:8989/graphql` e interface **GraphiQL** em `http://localhost:8989/graphiql`.

---

## Credenciais para Testes

Os seguintes usuários de teste são cadastrados através do script `seed.sql`:

| Nome | CPF | Senha | Perfil | Acesso Permitido |
| :--- | :--- | :--- | :--- | :--- |
| Carlos Silva | 111.222.333-44 | senha123 | CUSTOMER | Web |
| Maria Oliveira | 222.333.444-55 | maria456 | CUSTOMER | Web |
| João Santos | 333.444.555-66 | joao789 | CUSTOMER | Web |
| Ana Costa | 444.555.666-77 | ana2024 | CUSTOMER | Web |
| Admin AutoRent | 999.888.777-66 | admin123 | EMPLOYEE | Desktop e Web |

*Nota: O acesso à aplicação desktop é restrito exclusivamente a usuários com papel `EMPLOYEE`.*
