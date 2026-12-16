# 🌱 Creche Sementinhas — Módulo de Cadastro e Matrícula

Sistema **desktop** que substitui planilhas, pastas de papel e mensagens de WhatsApp no cadastro e na matrícula de uma creche real de Salto/SP. Foi desenvolvido em grupo como **Projeto Integrador** do curso de Análise e Desenvolvimento de Sistemas da **FATEC Indaiatuba**.

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-25-1E88E5)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-336791?logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white)

---

## O problema

A creche, com cerca de 50 crianças e 11 colaboradores, fazia tudo à mão: uma planilha por turma, uma ficha de anamnese e um contrato refeito no Word a cada matrícula, com os mesmos dados digitados três vezes. Na entrevista com os sócios e no mapeamento do processo (BPMN) apareceram oito problemas recorrentes:

| # | Problema | Como o sistema resolve |
|---|---|---|
| P1 | Vagas conferidas à mão, sem checar idade e capacidade | Idade calculada pela data de nascimento; vagas = capacidade − matrículas ativas |
| P2 | Pendências anotadas só na capa da pasta | Cada documento tem situação própria e pode ser consultado |
| P3 | Contrato refeito a cada vez, sem versões | Contrato versionado, com **uma única versão vigente** por matrícula |
| P4 | Tudo na pasta física | Pasta digital do aluno (PDF, JPEG e PNG de até 5 MB) |
| P5 | Dados de saúde e autorizados copiados à mão | Cadastro único reaproveitado no contrato e na ficha de anamnese |
| P6 | Mudanças sem registro de quem alterou e quando | Auditoria: usuário, data/hora, valor anterior e novo |
| P7 | Direção sem visão geral | Consultas de ocupação, pendências e contratos (relatórios em evolução) |
| P8 | Lista de retirada desatualizada | Pessoas autorizadas cadastradas por aluno (registro diário em evolução) |

---

## Funcionalidades

- **Login com perfis** (Secretaria, Direção e Suporte) e permissões por perfil
- **Cadastro** de alunos, responsáveis (legal e financeiro, que podem ser pessoas diferentes) e pessoas autorizadas a retirar a criança
- **Matrícula** com cálculo automático de idade e de **mensalidade por faixa etária**, e tratamento das crianças "andarilhas" (que ficam na turma anterior, mas pagam pela idade)
- **Ficha de anamnese** e **contrato** gerados em **PDF** para impressão, preenchidos com os dados já cadastrados
- **Upload de documentos** (foto 3x4, laudos, receitas, certidões) guardados no banco
- **Histórico de alterações** (auditoria) de todos os campos críticos
- **Gestão de usuários**, com senhas protegidas por **BCrypt**

---

## Tecnologias

| Camada | Tecnologia | Para quê |
|---|---|---|
| Linguagem | **Java 25** | Regras de negócio e aplicação |
| Interface | **JavaFX 25** + FXML + CSS | Telas desktop, desenhadas no Scene Builder |
| Banco de dados | **PostgreSQL 18** | Dados relacionais, em 3ª forma normal |
| Acesso a dados | **JDBC** (driver 42.7) | Conexão direta, sem framework, com `PreparedStatement` |
| Segurança | **jBCrypt** | Hash com salt das senhas |
| Documentos | **OpenPDF** | Geração do contrato e da ficha em PDF |
| Build | **Maven** (+ Shade) | Gera um único `.jar` executável |
| Testes | **JUnit 5** | Mais de 120 testes de regras e validações |
| Versionamento | **Git/GitHub** | Branches por funcionalidade, *pull requests* revisados e `main` protegida |

---

## Foco do trabalho

Mais do que telas, o projeto exercita o ciclo completo de um sistema de informação real:

- **Engenharia de requisitos:** regras de negócio (RN-01 a RN-12), requisitos funcionais (RF-01 a RF-11), não funcionais (RNF) e exceções (EX), com rastreabilidade até o código — os identificadores aparecem nos comentários
- **Modelagem:** BPMN do processo atual e do proposto, casos de uso, diagramas de sequência e modelo de domínio
- **Banco de dados:** 12 tabelas iniciais, normalização documentada e evolução por **scripts numerados** (`V1` a `V8`), sem nunca editar um script já executado
- **Arquitetura em camadas:** `Tela (FXML) → controller → service → dao → banco`; só o DAO tem SQL e só o service tem regra de negócio
- **Integridade e segurança:** transações que gravam várias tabelas ou nenhuma, índice único parcial garantindo um só contrato vigente e controle de acesso aplicado também na camada de serviço, não só escondendo botões
- **Qualidade:** validadores isolados e testados, e documentação de desempenho (Big O) nos pontos relevantes
- **Trabalho em equipe:** seis integrantes, divisão por frentes, revisão de código antes de cada *merge*

---

## Arquitetura

```
┌──────────────┐   ┌──────────────┐   ┌──────────────┐
│ PC Secretaria│   │ PC Direção   │   │ PC Suporte   │   JavaFX em cada computador
└──────┬───────┘   └──────┬───────┘   └──────┬───────┘
       └──────────────────┼──────────────────┘
                   rede local (offline)
                          │
                 ┌────────▼─────────┐
                 │  PostgreSQL 18   │   um computador servidor
                 └──────────────────┘
```

A creche trabalha em rede local, **sem internet**. Por isso a aplicação conecta direto no PostgreSQL, sem servidor de aplicação (a primeira versão, web com Spring Boot, foi descartada por esse motivo).

```
src/main/java/br/com/crechesementinhas/
├── model/        classes de dados (Aluno, Matricula, Contrato...)
├── dao/          acesso ao banco — único lugar com SQL
├── service/      regras de negócio e validações
├── controller/   lógica das telas
└── util/         conexão, sessão, transações, PDF, máscaras
database/         scripts SQL V1 a V8
```

---

## Como executar

Requisitos: **JDK 25**, **Maven 3.9** e **PostgreSQL 18**.

```bash
git clone https://github.com/Vitao-Campos/creche-sementinhas.git
cd creche-sementinhas
```

1. Crie o banco `creche` e execute os scripts de `database/` na ordem (`V1` a `V8`).
2. Copie `src/main/resources/db.properties.example` para `db.properties` e preencha com os dados do seu PostgreSQL (o arquivo está no `.gitignore`).
3. Rode:

```bash
mvn javafx:run      # executa o sistema
mvn test            # roda os testes
mvn package         # gera target/creche-sementinhas.jar
```

O passo a passo completo, com instalação do ambiente e regras do grupo, está em [`docs/DESENVOLVIMENTO.md`](docs/DESENVOLVIMENTO.md).

---

## Equipe

Projeto Integrador do Grupo B — FATEC Indaiatuba (Engenharia de Software II):
Beatriz, Ezequiel, Gabriel, Jonas, Júlio e Victor.

Todos os dados de exemplo usados nos testes são **fictícios**.
