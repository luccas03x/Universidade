<h1 align="center">Universidade</h1>
<p align="center"><i>Cadastro de alunos em Java com banco de dados MySQL</i></p>

<p align="center">
  <img src="img/web.png" alt="Telas da versão web do Universidade: lista de alunos e consulta SQL" width="100%">
</p>

<p align="center">
  <a href="https://luccas03x.github.io/Universidade/"><b>🔗 Abrir o Universidade no navegador</b></a>
</p>

---

## 📌 Sobre o projeto

O **Universidade** é um sistema simples de cadastro de alunos. Ele foi feito em aula na **Universidade São Judas Tadeu**, em novembro de 2023, acompanhando o professor, e foi o meu primeiro contato com a ligação entre um programa **Java** e um banco de dados **MySQL**.

Pelo menu do programa, dá para:

- **Cadastrar** um aluno com nome, RA, telefone, naturalidade e nota
- **Atualizar** os dados de um aluno (cada campo já vem preenchido com o valor atual)
- **Apagar** um aluno, com confirmação antes
- **Listar** todos os alunos em ordem alfabética
- **Buscar** alunos por parte do nome

O repositório também guarda o script com os **exercícios de SQL da aula**: criação de tabelas, `ALTER TABLE`, `INSERT`, `UPDATE`, `DELETE`, consultas com filtro e ordenação, chave estrangeira e `INNER JOIN`.

> ⚠️ **Projeto de 2023, revisado em 2026.** A versão enviada na época não compilava (os arquivos foram redigitados no GitHub e ficaram com erros) e só tinha a opção de cadastro. Na revisão, eu corrigi o código, completei o menu e organizei o projeto. A versão original continua no histórico de commits.

## 🖥️ Versão original e versão web

O programa é feito em **Java**, com as janelas do `JOptionPane` e os dados num banco **MySQL**. Esse tipo de programa não roda no navegador, então não dava para publicá-lo no GitHub Pages.

Por isso eu fiz uma **versão web** (pasta `docs/`) com as mesmas funções, em HTML, CSS e JavaScript. Ela funciona direto no navegador, sem instalar nada:

- O banco é um **SQLite** rodando no próprio navegador (biblioteca [sql.js](https://github.com/sql-js/sql.js)), com a mesma tabela e os mesmos comandos SQL do Java
- Depois de cada ação, a página mostra o **comando SQL que foi executado**, com os valores preenchidos
- Tem uma aba de **Consulta SQL** para testar qualquer comando na tabela `aluno`, com alguns exemplos prontos
- Os dados ficam salvos no navegador, e o botão **Restaurar dados de exemplo** volta tudo para o começo

<p align="center">
  <img src="img/original.png" alt="Telas do programa em Java: menu, cadastro, confirmação para apagar e lista de alunos" width="100%">
  <br>
  <sub>As telas do programa em Java: menu, cadastro, confirmação e lista de alunos</sub>
</p>

## 🛠️ Tecnologias

**Programa em Java**

- Java 17
- Swing (`JOptionPane`) para as janelas
- MySQL com JDBC (`mysql-connector-j`)
- Maven (dependências)
- NetBeans (IDE usada na aula)

**Versão web**

- HTML5, CSS3 e JavaScript puro, sem frameworks
- sql.js (SQLite compilado para WebAssembly)
- `localStorage` para guardar o banco
- GitHub Pages para publicar

## 📁 Estrutura

```
Universidade/
├── src/main/java/com/mycompany/universidade/
│   ├── Principal.java          # menu e janelas
│   ├── Aluno.java              # dados do aluno
│   ├── AlunoDAO.java           # comandos SQL (inserir, atualizar, apagar, listar, buscar)
│   └── ConnectionFactory.java  # conexão com o banco
├── sql/
│   ├── universidade.sql        # banco usado pelo programa
│   └── aula.sql                # exercícios de SQL feitos em aula
├── docs/                       # versão web (GitHub Pages)
├── db.properties.example       # modelo da configuração do banco
└── pom.xml
```

## ▶️ Como executar

**Versão web:** é só abrir o [link do site](https://luccas03x.github.io/Universidade/). Para rodar localmente, sirva a pasta `docs/` com um servidor simples (por exemplo, `python -m http.server` dentro dela), porque o navegador não carrega o banco abrindo o `index.html` direto do disco.

**Programa em Java:** ele precisa de um MySQL rodando na máquina.

1. Instale o **JDK 17 ou superior**, o **Maven** e o **MySQL**.
2. Crie o banco rodando o script `sql/universidade.sql`.
3. Configure o acesso ao banco: copie o `db.properties.example` como `db.properties` e coloque o seu usuário e senha. Também dá para usar as variáveis de ambiente `DB_URL`, `DB_USUARIO` e `DB_SENHA`. Sem nenhuma das duas, o programa tenta `root` sem senha.
4. Abra o projeto no NetBeans (ou outra IDE) e execute a classe `Principal`. Pelo terminal: `mvn compile exec:java`.

## 🔧 O que mudou na revisão

Olhando o projeto anos depois, estes eram os problemas da versão de 2023 e o que eu fiz com cada um:

- **O código não compilava.** Havia erros de digitação (`SOLException`, `J0ptionPane`, `jdbo:mysql`, `package.mycompany`), um `(` no lugar de `{`, ponto e vírgula e aspas faltando e um `pom.xml` incompleto. Corrigi tudo e organizei os arquivos na estrutura que o Maven espera (`src/main/java`).
- **O menu só cadastrava.** As opções de atualizar, apagar e listar estavam vazias. Implementei todas e acrescentei a busca por nome.
- **Classe `Aluno` incompleta.** Ela chamava *getters* e *setters* que não existiam e gravava o nome com `setInt`. Agora a classe guarda só os dados, e os comandos SQL ficam numa classe própria, o `AlunoDAO`.
- **Tipos errados.** O RA e o telefone eram `int`, que não comporta números com 10 ou 11 dígitos. O RA virou `long`, e o telefone, texto.
- **Java e banco desencontrados.** O programa usava o banco `Universidade` e a coluna `telefone_aluno`, mas o script criava o banco `alunos` sem telefone. Agora os dois usam a mesma tabela, com RA único e nota entre 0 e 10.
- **Senha do banco no código.** A senha do MySQL estava escrita no `ConnectionFactory`. Agora ela fica num arquivo `db.properties`, que não vai para o GitHub, ou em variáveis de ambiente.
- **Erros sem tratamento.** Clicar em "Cancelar" ou digitar letras num campo numérico derrubava o programa. Agora cada campo é validado e mostra uma mensagem clara, inclusive para RA repetido.
- **Script de aula que não rodava inteiro.** O `mysql.sql` tinha comandos com erro (`insert int`, `order by name`), usava um banco de exemplo que não existe na máquina de todo mundo (`sakila`) e apagava a tabela antes de inserir os dados. Ele virou o `sql/aula.sql`, que roda do começo ao fim, com os exercícios na mesma ordem.
