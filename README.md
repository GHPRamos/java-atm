# java-atm

Simulação de caixa eletrônico em Java — cadastro de usuários, operações bancárias e PIN com hashing BCrypt. Desenvolvido como meu primeiro projeto para aprendizado prático.

## Funcionalidades

- Cadastro de usuários com validação de CPF
- Criação de contas bancárias vinculadas ao usuário
- Depósito, saque e transferência entre contas
- Extrato com histórico de transações
- PIN protegido com hashing BCrypt

## Estrutura do projeto

```
src/
└── App.java        # Todas as classes do projeto
lib/
└── jbcrypt-*.jar   # Dependência para hashing de PIN
```

## Classes principais

| Classe | Responsabilidade |
|--------|-----------------|
| `ATMService` | Fachada principal — sessões de usuário e admin |
| `Account` | Saldo e operações financeiras |
| `User` | Dados do usuário e PIN com BCrypt |
| `Transaction` | Registro imutável de cada movimentação |
| `Hasher` | Wrapper sobre jBCrypt |
| `CpfValidator` | Validação do dígito verificador do CPF |

## Como rodar

Abra o projeto no VS Code com a extensão **Extension Pack for Java** instalada e execute `App.java`.
