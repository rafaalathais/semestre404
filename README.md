<p align="center">
  <img src="docs/prints/gif-banner-semestre404.gif" alt="Semestre 404" width="100%">
</p>

# Semestre 404
**Semestre 404** é um jogo *single-player* nos gêneros **Visual Novel** e **Point-and-Click**, inspirado na dinâmica de o Jogo da Vida. Ambientado no curso de Bacharelado em Tecnologia da Informação (BTI) da UFRN, o jogador assume o papel de um estudante inicialmente 4º que precisa equilibrar quatro métricas fundamentais para qualquer estudante: **Sanidade, Tempo, Notas e Dinheiro**. O jogador escolhe grades curriculares, enfrenta imprevistos e toma decisões de carreira e vida acadêmica.

<center><img src="frontend-godot/assets/cenarios/Cenários%20-%20semestre404/tela_inicial_1.png" width="500"/></center>

## Tecnologias
* **Front-end (Jogo):** Godot Engine 4.7 (GDScript, renderizador *Compatibility* para suporte Web/Desktop).
* **Back-end (API & Regras de Negócio):** Java e Spring Boot (Spring Web, Spring Data JPA).
* **Banco de Dados:** MySQL 8+.
* **Testes unitários:** JUnit 5.

## Versão do Java
```
java 26.0.2.1 2026-08-18
Java(TM) SE Runtime Environment (build 26.0.2.1+1-7)
Java HotSpot(TM) 64-Bit Server VM (build 26.0.2.1+1-7, mixed mode, sharing)
```

## Estrutura do repositório:
```text
semestre404/
├── backend-spring/          # API REST, regras de domínio em POO, persistência e testes JUnit
│   └── src/
│       ├── main/java/com/grupo/semestre404/
│       │   ├── controller/  # Endpoints REST (/save-jogo/login, /save-jogo/jogada)
│       │   ├── dto/         # Objetos de transferência de dados (EventoRequestDTO)
│       │   ├── exception/   # Exceções personalizadas (RegraJogoException)
│       │   ├── model/       # Entidades JPA e modelo de domínio rico (SaveJogo, Jogador, JogadorAtributos, Efeito)
│       │   ├── repository/  # Interfaces Spring Data JPA
│       │   └── service/     # Regras de negócio, Factory, Conquistas e Finais
│       └── test/            # Testes unitários com JUnit 5
├── frontend-godot/          # Cenas (.tscn), scripts (.gd), roteiros (.json) e assets visuais
└── docs/                    # Diagramas UML e documentação da arquitetura
```
## Arquitetura e Requisitos de POO
### 1. Classes Abstratas e Herança
* **`EventoEscolha` (`service/evento`):** Classe abstrata que define o contrato `executarEventoEscolha(SaveJogo save)` para processar qualquer decisão tomada pelo jogador no Godot.
  * **Subclasses Concretas:** `EventoEscolhaCarta` (sorteio de eventos aleatórios de sorte/azar), `EventoEscolhaDialogo` (escolhas narrativas) e `EventoEscolhaGrade` (aplica multiplicadores de dificuldade conforme a grade curricular escolhida).
* **`FinalJogador` (`service/finaljogo`):** Classe abstrata que encapsula `titulo` e `descricao` (`protected`) e define o método abstrato `verificarElegibilidade(JogadorAtributos attr)`.
  * **Subclasses Concretas:** `FinalJogadorAcademico`, `FinalJogadorEmpreendedor`, `FinalJogadorBurnout` e `FinalJogadorJubilado`. 

### 2. Interface 
* **`Conquista`**: Interface que define os contratos `foiAlcancada` e `getTitulo` para processar se uma conquista foi alcançada e retornar seu respectivo título.
  * **Subclasses Concretas:** `ConquistaMenteSa` e `ConquistaMilionario`

### 3. Tratamento de Exceções e Testes Unitários
* **Exceções:** A classe `RegraJogoException` trata violações de regras de negócio (como credenciais inválidas no login, save inexistente ou saldo insuficiente para cartas), sendo capturada no `SaveJogoController` para retornar respostas HTTP adequadas ao Godot.
* **Testes Unitários:** Implementados com **JUnit 5** em `src/test/java`, validando os limites de encapsulamento do `JogadorAtributos`, a criação de instâncias na Factory, o polimorfismo das conquistas/finais e o lançamento de exceções.

### 4. Padrões de Projeto e Justificativas
* **Factory (`EventoEscolhaFactory`):** Centraliza a criação das subclasses de `EventoEscolha` a partir do campo `tipoEvento` recebido no `EventoRequestDTO`. *Justificativa:* Evita condicionais espalhadas pelo `Service` e `Controller` e facilita a adição de novos tipos de eventos sem modificar o fluxo existente.

* **Arquitetura em Camadas:** Separação entre apresentação (Godot), camada de entrada REST (`controller`), regras de negócio em Java puro (`service`) e persistência (`repository` / `model`), isolando a lógica de domínio da infraestrutura de banco de dados.

### 5. Documentação e Diagrmas UML
* **Diagramas UML**: Os diagrams das classes mais importantes do projeto com uso dos conceitos de relacinamentos de classes como associação, agregação, herança e composição.
* **Documentação**: Documentação do projeto gerado com javadoc a partir do plugin fornecido pelo Maven. `./mvnw javadoc:javadoc "-Ddoclint=none"` gera a documentação que fica localizada originalmente na pasta target/.

## Como Executar o Projeto

### Pré-requisitos
* **Java JDK 17** 
* **MySQL Server 8+** rodando localmente
* **Godot Engine 4.7+**

### Configurar e Rodar o Back-end 
1. Certifique-se de que o serviço do MySQL está ativo na porta `3306`.
2. Abra o arquivo `backend-spring/src/main/resources/application.properties` e configure o usuário e senha do seu MySQL local (o banco `semestre404` será criado automaticamente):
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/semestre404?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=SUA_SENHA_MYSQL
   spring.jpa.hibernate.ddl-auto=update
   ```
3. Pelo terminal, acesse a pasta `backend-spring` e inicie a aplicação:
   ```bash
   cd backend-spring
   ./mvnw.cmd spring-boot:run 
   ```
   *(A API estará disponível em `http://localhost:8080`)*.

### Executar os Testes Unitários (JUnit)
Na pasta `backend-spring`, execute:
```bash
./mvnw test
```

### Rodar o Front-end (Godot)
1. Abra o **Godot Engine 4**, clique em **Importar** e selecione o arquivo `frontend-godot/project.godot`.
2. Com o back-end rodando na porta `8080`, aperte **F5** no Godot para iniciar o jogo a partir da tela de login ou clique no play presente no canto superir direito.


## Autores
Este projeto foi desenvolvido por:

<table>
  <tr>
    <td align="center">
      <a href="https://github.com/biancassza">
        <img src="https://github.com/biancassza.png" width="100px;" style="border-radius: 50%;"/><br>
        <sub><b>Bianca Karolinne</b></sub>
      </a><br>
      <sub>Desenvolvedor</sub>
    </td>
    <td align="center">
      <a href="https://github.com/juliocesar-candido">
        <img src="https://github.com/juliocesar-candido.png" width="100px;" style="border-radius: 50%;"/><br>
        <sub><b>Júlio Cândido</b></sub>
      </a><br>
      <sub>Desenvolvedor</sub>
    </td>
    <td align="center">
      <a href="https://github.com/rafaalathais">
        <img src="https://github.com/rafaalathais.png" width="100px;" style="border-radius: 50%;"/><br>
        <sub><b>Rafaela Thais</b></sub>
      </a><br>
      <sub>Desenvolvedor</sub>
    </td>
  </tr>
</table>

