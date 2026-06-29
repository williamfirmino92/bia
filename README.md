# Loopi — Seu loop diário, no horário certo

Aplicativo mobile de gestão de rotas e alertas de deslocamento, desenvolvido como Projeto Integrador no SENAC. Ajuda alunos a organizar seus trajetos diários com notificações inteligentes baseadas no tempo de viagem real, calculado via integração com a API do Mapbox.

---

## Sobre o Projeto

O **Loopi** é uma plataforma que aprende com a rotina do usuário. Após cadastrar um trajeto (origem → destino), o app calcula automaticamente o horário em que o usuário precisa sair de casa para chegar no horário desejado, considerando o meio de transporte utilizado e uma margem de antecedência personalizada.

### Funcionalidades

- Login e cadastro de conta com autenticação JWT
- Criação de até 3 rotas (loops) por usuário
- Cálculo automático do horário de notificação via Mapbox Directions API
- Autocomplete de endereços com limite geográfico para o Rio de Janeiro
- Iniciar, cancelar e registrar chegada em uma viagem
- Cálculo de tempo médio de deslocamento por rota
- Suporte a múltiplos tipos de transporte: Carro, Ônibus, Bicicleta, A pé, Uber, Metrô, Trem, Barca, Van
- Soft delete: rotas e alertas são desativados, não excluídos permanentemente

---

## Tecnologias Utilizadas

| Camada | Tecnologia |
|---|---|
| Frontend | React Native 0.81.5 com Expo 54 |
| Backend | Java 21 com Spring Boot 4.0.3 |
| Banco de dados | H2 (em memória) |
| Autenticação | Spring Security + JWT (jjwt 0.11.5) |
| Integração de mapas | Mapbox Geocoding & Directions API |
| Navegação | React Navigation (Stack + Bottom Tabs) |
| HTTP Client | Axios |

---

## Estrutura do Projeto

```
bia/
├── backend/loopi-api/      # API REST em Spring Boot
└── frontend/loopi-app/     # App mobile em React Native/Expo
```

---

## Pré-requisitos

- **Node.js** (v18 ou superior)
- **Java JDK 21** ou superior
- **Maven** instalado (`brew install maven` no Mac)
- **Expo Go** instalado no celular (para testar no dispositivo físico)

---

## Como Rodar o Backend

### Pelo IntelliJ IDEA

1. Abra a pasta `backend/loopi-api` no IntelliJ
2. Aguarde o Maven baixar as dependências
3. Clique em **Run** no arquivo `LoopiApplication.java`
4. O servidor inicia na porta **8080**

### Pelo Terminal

```bash
cd backend/loopi-api
mvn spring-boot:run
```

Quando aparecer no console:
```
Tomcat started on port(s): 8080 (http)
```
o backend está pronto.

### Variável de Ambiente (Mapbox)

Para usar as funcionalidades de mapa e cálculo de rota, é necessário definir o token do Mapbox antes de iniciar:

```bash
export MAPBOX_TOKEN=pk.eyJ1Ijoic...   # substitua pelo seu token
mvn spring-boot:run
```

> Sem o token, o backend ainda sobe normalmente. Apenas as rotas que calculam tempo de viagem (`POST /api/alertas` e `GET /api/mapa/sugestoes`) retornarão erro.

### Banco de Dados (H2 Console)

O banco é em memória e é populado automaticamente com um usuário de teste ao iniciar.

Acesse o painel do banco pelo navegador:
```
http://localhost:8080/h2-console
```

Configurações de acesso:
- **JDBC URL:** `jdbc:h2:mem:loopidb`
- **User:** `sa`
- **Password:** *(deixar em branco)*

> **Atenção:** por ser um banco em memória, os dados são apagados toda vez que o backend é reiniciado. O usuário de teste é recriado automaticamente.

---

## Como Rodar o Frontend

### Instalar dependências (somente na primeira vez)

```bash
cd frontend/loopi-app
npm install
```

---

### Configurar o IP do Backend

O celular e o computador precisam estar na **mesma rede Wi-Fi**. Descubra o IP local do computador e atualize o arquivo `src/app/services/api.js`:

**Mac/Linux:**
```bash
ipconfig getifaddr en0
```

**Windows:**
```bash
ipconfig   # procure o Endereço IPv4
```

Depois, edite o arquivo:
```js
// src/app/services/api.js
const api = axios.create({
    baseURL: 'http://SEU_IP_AQUI:8080/api',
    ...
});
```

> O IP muda a cada vez que a máquina conecta em uma rede diferente. Lembre de atualizar quando trocar de rede.

---

### Rodar no Celular (dispositivo físico com Expo Go)

1. Instale o app **Expo Go** no celular (Android ou iOS)
2. Certifique-se de que o celular e o computador estão na **mesma rede Wi-Fi**
3. Configure o IP conforme explicado acima
4. Inicie o Expo:
   ```bash
   npx expo start
   ```
5. Escaneie o QR Code que aparecer no terminal com o app Expo Go

---

### Rodar no Emulador Android (Android Studio)

1. Abra o Android Studio e inicie um AVD (emulador)
2. Atualize o `src/app/services/api.js`:
   ```js
   baseURL: 'http://10.0.2.2:8080/api',
   ```
3. Inicie o Expo:
   ```bash
   npx expo start --android
   ```

> `10.0.2.2` é o alias padrão do emulador Android para acessar o `localhost` do computador host.

---

### Rodar no Simulador iOS (Mac com Xcode)

1. Atualize o `src/app/services/api.js`:
   ```js
   baseURL: 'http://localhost:8080/api',
   ```
2. Inicie o Expo:
   ```bash
   npx expo start --ios
   ```

---

## Como Testar

### Credenciais de Exemplo (já cadastradas no banco)

| Campo | Valor |
|---|---|
| E-mail | `teste@loopi.com` |
| Senha | `Teste123` |

> O usuário de teste é criado automaticamente toda vez que o backend sobe, via `data.sql`.

### Fluxo de Teste

1. **Login com conta existente** → use `teste@loopi.com` / `Teste123`
2. **Cadastro de nova conta** → toque em "Cadastre-se" na tela de login, preencha os dados em 2 etapas e aceite os termos
3. **Criar um loop** → na tela inicial, toque no botão **+** e preencha origem, destino e horário de chegada
4. **Iniciar uma viagem** → no card do próximo loop, toque em **INICIAR LOOP**
5. **Registrar chegada** → ao chegar ao destino, acesse a tela de chegada
6. **Ver perfil e sair** → acesse a aba de perfil para ver os dados da conta e o botão de logout

---

## Endpoints da API

### Autenticação

| Método | Endpoint | Descrição | Autenticação |
|---|---|---|---|
| `POST` | `/api/auth/login` | Login — retorna token JWT | Não |
| `POST` | `/api/usuarios` | Cadastro de novo usuário | Não |

### Usuários

| Método | Endpoint | Descrição | Autenticação |
|---|---|---|---|
| `GET` | `/api/usuarios` | Listar todos os usuários | Sim |
| `GET` | `/api/usuarios/{id}` | Buscar usuário por ID | Sim |
| `PUT` | `/api/usuarios/{id}` | Atualizar usuário | Sim |
| `DELETE` | `/api/usuarios/{id}` | Desativar usuário | Sim |

### Rotas (Loops)

| Método | Endpoint | Descrição | Autenticação |
|---|---|---|---|
| `GET` | `/api/rotas` | Listar todas as rotas | Sim |
| `GET` | `/api/rotas/{id}` | Buscar rota por ID | Sim |
| `GET` | `/api/rotas/usuario/{id}` | Listar rotas do usuário | Sim |
| `POST` | `/api/rotas` | Criar nova rota | Sim |
| `PUT` | `/api/rotas/{id}` | Atualizar rota | Sim |
| `PATCH` | `/api/rotas/{id}/iniciar` | Iniciar viagem | Sim |
| `PATCH` | `/api/rotas/{id}/cancelar` | Cancelar viagem | Sim |
| `PATCH` | `/api/rotas/{id}/chegada` | Registrar chegada | Sim |
| `DELETE` | `/api/rotas/{id}` | Desativar rota | Sim |

### Alertas e Transportes

| Método | Endpoint | Descrição | Autenticação |
|---|---|---|---|
| `POST` | `/api/alertas` | Criar alerta (calcula horário via Mapbox) | Sim |
| `PUT` | `/api/alertas/{id}` | Atualizar alerta | Sim |
| `DELETE` | `/api/alertas/{id}` | Desativar alerta | Sim |
| `POST` | `/api/transportes` | Associar transporte a uma rota | Sim |
| `PUT` | `/api/transportes/{id}` | Atualizar transporte | Sim |

### Mapas

| Método | Endpoint | Descrição | Autenticação |
|---|---|---|---|
| `GET` | `/api/mapa/sugestoes?busca=...` | Autocomplete de endereços (RJ) | Sim |
| `GET` | `/api/mapas/teste-rota` | Calcular tempo e distância | Sim |

---

## Como Autenticar nas Requisições

Após o login, todas as requisições devem incluir o token JWT no cabeçalho:

```
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

O token é válido por **24 horas**. Após expirar, é necessário fazer login novamente.

---

## Observações

- O banco de dados H2 é reiniciado junto com o backend — todos os cadastros feitos durante o teste são perdidos ao reiniciar o servidor, exceto o usuário de teste que é recriado automaticamente
- O máximo de rotas ativas por usuário é **3**
- O cálculo do horário de notificação usa a fórmula: `Hora de chegada - Tempo de viagem (Mapbox) - Antecedência configurada`
- Para transporte público (Ônibus, Metrô, Trem, Barca, Van), o Mapbox usa o perfil `driving` como aproximação — não reflete o tempo real do transporte público
- Lembre de atualizar o `baseURL` no frontend sempre que mudar a forma de rodar (web, emulador, celular físico) ou trocar de rede Wi-Fi
