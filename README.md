# Pet Bem-Estar

<p align="center">
  <img src="src/main/resources/static/images/logo.jpg" alt="Logo Pet Bem-Estar" width="900" />
</p>

## Descrição do Projeto

O **Pet Bem-Estar** é uma aplicação web desenvolvida em Java com Spring Boot para o gerenciamento de um pet shop / clínica veterinária. O sistema permite organizar o cadastro de clientes (tutores) e seus respectivos animais de estimação de forma simples e segura, contando com autenticação de usuários e persistência em banco de dados MySQL.

## Funcionalidades

- **Autenticação de Usuários:** Cadastro de novos usuários, login e logout com proteção de rotas via interceptor e criptografia de senhas.
- **Agenda de Hoje (Balcão):** Tela inicial (`Início`) exibindo os atendimentos do dia ordenados por horário, telefone do tutor e troca rápida de situação.
- **Gerenciamento de Clientes:** Listagem, cadastro, visualização de detalhes, edição e remoção de clientes.
- **Gerenciamento de Animais (Pets):** Cadastro, listagem, ficha do bicho com histórico de atendimentos (do mais recente para o mais antigo), edição e remoção de animais vinculados aos seus respectivos clientes, com suporte a espécie e porte.
- **Gerenciamento de Atendimentos:** Agendamento escolhendo o bicho, tipo de serviço (`Banho`, `Tosa`, `Banho e Tosa`, `Consulta`), data, horário e valor; controle de situação (`Marcado`, `Realizado`, `Desmarcado`, `Faltou`); bloqueio de choque de horário (liberando quando desmarcado) e validação dos dias de consulta da Dra. Fernanda (terça, quinta e sábado).
- **Faturamento Mensal:** Consulta do valor total recebido por mês, ano e dia opcional, somando apenas atendimentos realizados.
- **Fidelidade de Clientes:** Acompanhamento da quantidade de atendimentos realizados por cliente.
- **API/Rotas de Tutores:** Gerenciamento e consulta de tutores.

### O que foi feito em cada etapa

1. **O serviço no meio:** Foram criadas as classes de serviço `ClienteService`, `AnimalService` e `TutorService` entre as telas e o banco de dados. Agora, os controllers (`ClienteController`, `AnimalController`, `TutorController` e `ClienteFormatter`) chamam apenas os serviços, e só os serviços acessam os DAOs (tanto nas páginas quanto nas rotas JSON).
2. **Cliente com bicho não sai:** Foi criada a exceção `RegraDeNegocioException`. Se alguém tentar excluir um cliente que ainda tem animais cadastrados, o `ClienteService` bloqueia a exclusão e lança essa exceção, mantendo o cliente na lista e mostrando uma mensagem clara na tela `clientes.html`. Clientes sem animais são removidos normalmente.
3. **Um telefone, um cliente:** O `ClienteService` e o `ClienteDAO` passam a verificar se o telefone já existe antes de salvar. O sistema não deixa cadastrar dois clientes com o mesmo telefone e mostra o aviso em `form-cliente.html` sem apagar o que já foi digitado. Na edição, o cliente pode manter o próprio telefone, mas não pode usar o de outro cliente.
4. **A ficha do cliente:** Na lista de clientes, clicar no nome de um cliente abre a página `detalhe-cliente.html` com o nome, o telefone e todos os animais ligados a ele, buscados diretamente do banco por uma consulta JPQL no `AnimalDAOJPA` filtrando pelo id do cliente.
5. **Login e cadastro de usuário:** Foram criados `Usuario`, `UsuarioDAO`, `UsuarioDAOJPA`, `UsuarioService`, `UsuarioPaginaController` e as telas `login.html` e `cadastro.html`. A senha é salva criptografada com hash (`BCryptPasswordEncoder`), o `LoginInterceptor` leva para a tela de login quem não estiver logado e, depois de entrar, aparece um link para sair (`/logout`).
6. **A cara do Pet Bem-Estar:** A logo do petshop (`src/main/resources/static/images/logo.jpg`) foi colocada no topo de todas as páginas e o arquivo `src/main/resources/static/css/estilo.css` foi ligado a todo o sistema (inclusive login e cadastro) para deixar cabeçalho, botões, tabelas e mensagens de erro com o mesmo visual.
7. **Agendamento completo de atendimentos:** Foram criados os enums `TipoServico` (`Banho`, `Tosa`, `Banho e Tosa`, `Consulta`) e `StatusAtendimento` (`Marcado`, `Realizado`, `Desmarcado`, `Faltou`), adicionados `tipoServico`, `valor` e `status` em `Atendimento`, e simplificado o formulário `form-atendimento.html` para escolher o bicho direto na lista com troca rápida de situação na tabela.
8. **Regras de horário e dias da Dra. Fernanda:** O `AtendimentoService` e o `AtendimentoDAOJPA` passaram a impedir dois atendimentos no mesmo dia e horário (liberando o horário quando o atendimento anterior estiver `Desmarcado`) e a restringir serviços do tipo `Consulta` para terças, quintas e sábados, exibindo mensagens claras em caso de violação.
9. **Histórico de atendimentos do bicho:** Criada a rota `/animais/{id}` e a página `detalhe-animal.html` exibindo os dados do bicho, do tutor e todos os atendimentos ordenados do mais recente para o mais antigo (`ORDER BY dataAtendimento DESC`).
10. **Faturamento mensal:** Criados `FaturamentoController` (`/faturamento`) e `faturamento.html` com filtros separados para mês, dia (opcional) e ano, somando exclusivamente os atendimentos com situação `Realizado`.
11. **Agenda de Hoje no balcão e Fidelidade:** Criado `HomeController` com a tela inicial `inicio.html` (acessível pela aba `Início`) mostrando os atendimentos do dia, telefone do tutor e alteração direta da situação, além da tela de `Fidelidade` contabilizando atendimentos realizados.
## Acesso ao Projeto

### Pré-requisitos

- **Java 17** ou superior
- **MySQL** em execução na porta `3306`
- **Git** (para clonar o repositório)

### Passo a passo para rodar localmente

1. **Clone o repositório:**
   ```bash
   git clone https://github.com/jpzxcf/pet-bem-estar-novo.git
   cd pet-bem-estar-novo
   ```

2. **Configure o banco de dados:**
   Certifique-se de que o MySQL está ativo. O projeto já cria o banco `petbemestar_spring` automaticamente caso não exista. Se necessário, ajuste usuário e senha em [`src/main/resources/application.properties`](src/main/resources/application.properties):
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/petbemestar_spring?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
   spring.datasource.username=root
   spring.datasource.password=admin
   ```

3. **Execute a aplicação usando o Maven Wrapper:**
   - **Windows (PowerShell/CMD):**
     ```cmd
     .\mvnw.cmd spring-boot:run
     ```
   - **Linux/macOS:**
     ```bash
     ./mvnw spring-boot:run
     ```

4. **Acesse no navegador:**
   Abra `http://localhost:8080` para utilizar o sistema (ou `http://localhost:8080/login`).



## Tecnologias Utilizadas

- **Java 17**
- **Spring Boot** (Web MVC, Data JPA, Thymeleaf, Validation)
- **Spring Security Crypto** (criptografia de senhas)
- **Hibernate / JPA**
- **MySQL** (`mysql-connector-j`)
- **Thymeleaf**, **HTML5** e **CSS3**
- **Maven** (com Maven Wrapper)
