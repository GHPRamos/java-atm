import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

class Hasher {
    // Work factor 12 = ~100ms per hash on modern hardware.
    // High enough to be impractical for brute-force, low enough for login UX.
    private static final int WORK_FACTOR = 12;

    public static String hash(String input) {
        // BCrypt.gensalt() generates a cryptographically random salt and embeds it
        // in the returned string, so we never need to store the salt separately.
        return BCrypt.hashpw(input, BCrypt.gensalt(WORK_FACTOR));
    }

    // Must use BCrypt.checkpw instead of equals() because each hash call produces
    // a different string (different salt), even for the same input.
    public static boolean verify(String input, String storedHash) {
        if (input == null || storedHash == null) return false;
        return BCrypt.checkpw(input, storedHash);
    }
}

class CpfValidator {
    public static boolean validateCpf(String input) {
        // format validation
        if (input == null) return false;
        input = input.replaceAll("\\D", "");
        if (input.length() != 11) {
            return false;
        }

        // repetition blocker
        boolean isDigitRepetition = true;
        char firstChar = input.charAt(0);
        for (int i = 1; i < input.length(); i++) {
            if (input.charAt(i) != firstChar) {
                isDigitRepetition = false;
                break;
            }
        }
        if (isDigitRepetition) {
            return false;
        }

        // sums for validation
        int firstValidationSum = 0;
        int secondValidationSum = 0;
        for (int i = 0; i < 9; i++) {
            int digit = input.charAt(i) - '0';
            firstValidationSum += digit*(10-i);
            secondValidationSum += digit*(11-i);
        }

        // expected validator digits
        int firstExpectedValidatorDigit = 11 - (firstValidationSum % 11);
        if (firstExpectedValidatorDigit >= 10) {
            firstExpectedValidatorDigit = 0;
            }
        secondValidationSum += firstExpectedValidatorDigit*2;
        int secondExpectedValidatorDigit = 11 - (secondValidationSum % 11);
        if (secondExpectedValidatorDigit >= 10) {
            secondExpectedValidatorDigit = 0;
        }

        // validators
        boolean validator1MatchesExpected = input.charAt(9) - '0' == firstExpectedValidatorDigit;
        boolean validator2MatchesExpected = input.charAt(10) - '0' == secondExpectedValidatorDigit;

        // return
        return validator1MatchesExpected && validator2MatchesExpected;
    }
}

class User {
    // fields
    private String userId;
    private String fullName;
    private String cpf;

    // constructor
    public User(String userId, String fullName, String cpf) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Invalid UserId");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Invalid Name");
        }
        if (!CpfValidator.validateCpf(cpf)) {
            throw new IllegalArgumentException("Invalid CPF");
        }
        this.userId = userId;
        this.fullName = fullName;
        this.cpf = cpf.replaceAll("\\D", "");
    }

    // getters
    public String getUserId() {
        return this.userId;
    }
    public String getFullName() {
        return this.fullName;
    }
    public String getCpf() {
        return this.cpf;
    }

    // setters
    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Invalid Name");
        }
        this.fullName = fullName;
    }

}

enum TransactionType {
    DEPOSIT, WITHDRAW;
}

class Transaction {
    // fields
    private TransactionType type;
    private BigDecimal value;
    private LocalDateTime time;

    // constructor
    public Transaction(TransactionType type, BigDecimal value) {
        this.type = type;
        this.value = value;
        this.time = LocalDateTime.now();
    }

    // getters
    public TransactionType getType() {
        return this.type;
    }

    public BigDecimal getValue() {
        return this.value; 
    }

    public LocalDateTime getTimestamp() { 
        return this.time;
    }
}

class Account {
    // fields
    private User owner;
    private String accountId;
    private String pinHash;
    private BigDecimal balance;
    private ArrayList<Transaction> extract;
    private boolean ativa;

    // constructor
    public Account(User owner, String accountId, String pin) {
        if (owner == null) {
            throw new IllegalArgumentException("Owner cannot be null");
        }
        if (pin == null || pin.length() < 4) {
            throw new IllegalArgumentException("Invalid PIN");
        }
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("Invalid accountId");
        }
        this.owner = owner;
        this.accountId = accountId;
        this.pinHash = Hasher.hash(pin);
        this.balance = BigDecimal.ZERO.setScale(2);
        this.extract = new ArrayList<>();
        this.ativa = true;
    }
    
    // getters
    public String getOwnerId() {
        return owner.getUserId();
    }
    
    public String getAccountId() {
        return this.accountId;
    }

    public BigDecimal getBalance() {
        return this.balance;
    }

    public List<Transaction> getExtract() {
        return List.copyOf(this.extract);
    }

    public boolean estaAtiva() {
        return this.ativa;
    }

    public void desativar() {
        this.ativa = false;
    }

    // pin verifier
    public boolean verifyPin(String input) {
        return Hasher.verify(input, this.pinHash);
    }

    // balance methods
    public void deposit(BigDecimal depositValue) {
        if (depositValue == null) {
            throw new IllegalArgumentException("Deposit value cannot be null");
        }
        depositValue = depositValue.setScale(2, RoundingMode.HALF_EVEN);
        if (depositValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit value cannot be zero or negative");
        }
        this.balance = this.balance.add(depositValue).setScale(2, RoundingMode.HALF_EVEN);
        extract.add(new Transaction(TransactionType.DEPOSIT, depositValue));
    }

    public boolean tryWithdraw(BigDecimal withdrawValue) {
        if (withdrawValue == null) {
            throw new IllegalArgumentException("Withdraw value cannot be null");
        }
        withdrawValue = withdrawValue.setScale(2, RoundingMode.HALF_EVEN);
        if (withdrawValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdraw value cannot be zero or negative");
        }
        if (balance.compareTo(withdrawValue) < 0) {
        return false; 
        }
        this.balance = this.balance.subtract(withdrawValue).setScale(2, RoundingMode.HALF_EVEN);
        extract.add(new Transaction(TransactionType.WITHDRAW, withdrawValue));
        return true;
    }
}

class ATM {

    // Todas as contas cadastradas no sistema.
    // Chave: o ID da conta (String). Valor: o objeto Account correspondente.
    private HashMap<String, Account> contas;

    // A conta que está sendo usada agora. null = ninguém logado.
    private Account contaLogada;

    // O construtor inicializa o mapa vazio e garante que contaLogada começa como null.
    // 'new HashMap<>()' — o '<>' vazio aqui é uma abreviação: o Java já sabe pelos campos
    // declarados acima que o tipo é HashMap<String, Account>, então não precisa repetir.
    public ATM() {
        this.contas = new HashMap<>();
        this.contaLogada = null;
    }

    // -------------------------------------------------------------------------
    // OPERAÇÕES DE ADMIN
    // -------------------------------------------------------------------------

    // Cria uma conta nova e a registra no mapa.
    // Retorna a conta criada — útil para testes e para a UI mostrar o ID gerado.
    public Account criarConta(User user, String accountId, String pin) {
        // containsKey pergunta ao mapa: "você já tem uma entrada com essa chave?"
        // Se sim, não podemos criar outra — IDs precisam ser únicos.
        if (contas.containsKey(accountId)) {
            throw new IllegalArgumentException("Já existe uma conta com esse ID: " + accountId);
        }
        Account nova = new Account(user, accountId, pin);
        // put(chave, valor) insere no mapa. Se a chave já existir, sobrescreve —
        // mas protegemos contra isso com o containsKey acima.
        contas.put(accountId, nova);
        return nova;
    }

    // Desativa uma conta. Ela continua existindo no mapa (para histórico),
    // mas o login será bloqueado a partir de agora.
    public void desativarConta(String accountId) {
        // get(chave) devolve o valor associado, ou null se a chave não existir.
        Account conta = contas.get(accountId);
        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada: " + accountId);
        }
        conta.desativar();
    }

    // -------------------------------------------------------------------------
    // OPERAÇÕES DE SESSÃO
    // -------------------------------------------------------------------------

    // Tenta fazer login. Retorna true se conseguiu, false se não.
    // Motivo de retornar boolean em vez de lançar exceção:
    // credencial errada é um evento esperado (usuário digitou errado),
    // não um erro de programação — então false é mais adequado que exception.
    public boolean login(String accountId, String pin) {
        Account conta = contas.get(accountId);
        if (conta == null) return false;       // conta não existe
        if (!conta.estaAtiva()) return false;  // conta desativada
        if (!conta.verifyPin(pin)) return false; // PIN errado
        this.contaLogada = conta;
        return true;
    }

    public void logoff() {
        // Simplesmente esquece qual conta estava ativa.
        // O objeto Account continua existindo no mapa — só deixamos de apontar pra ele.
        this.contaLogada = null;
    }

    public boolean estaLogado() {
        return this.contaLogada != null;
    }

    // -------------------------------------------------------------------------
    // OPERAÇÕES DE USUÁRIO
    // -------------------------------------------------------------------------

    // Método privado auxiliar — centraliza a checagem de login.
    // Privado porque é detalhe interno do ATM; nenhuma outra classe precisa chamar isso.
    // IllegalStateException (não IllegalArgumentException) porque o problema não é
    // o argumento passado — é o estado do objeto ATM nesse momento (sem login).
    private void exigirLogin() {
        if (this.contaLogada == null) {
            throw new IllegalStateException("Nenhuma conta autenticada no momento.");
        }
    }

    public void depositar(BigDecimal valor) {
        exigirLogin();
        contaLogada.deposit(valor);
    }

    public boolean sacar(BigDecimal valor) {
        exigirLogin();
        return contaLogada.tryWithdraw(valor);
    }

    // Transferência: saca da conta ativa, deposita na conta destino.
    // Retorna false se a conta destino não existir, estiver desativada ou o saldo for insuficiente.
    public boolean transferir(String contaDestinoId, BigDecimal valor) {
        exigirLogin();

        // Impede transferência para a própria conta — não faz sentido e geraria
        // entradas duplicadas no extrato sem movimentação real de dinheiro.
        if (contaDestinoId.equals(contaLogada.getAccountId())) {
            throw new IllegalArgumentException("Não é possível transferir para a própria conta.");
        }

        Account destino = contas.get(contaDestinoId);
        if (destino == null) return false;
        if (!destino.estaAtiva()) return false;

        // O saque é feito primeiro. Se não tiver saldo, tryWithdraw retorna false
        // e paramos aqui — o depósito nunca acontece. Isso garante que o dinheiro
        // não some da origem sem chegar no destino.
        boolean sacou = contaLogada.tryWithdraw(valor);
        if (!sacou) return false;

        destino.deposit(valor);
        return true;
    }

    public BigDecimal verSaldo() {
        exigirLogin();
        return contaLogada.getBalance();
    }

    public List<Transaction> verExtrato() {
        exigirLogin();
        return contaLogada.getExtract();
    }
}

public class App {

    public static void main(String[] args) {
        testarCpfValidator();
        testarHasher();
        testarUser();
        testarAccount();
        testarATM();
    }

    // Imprime [PASSOU] ou [FALHOU] comparando o que esperávamos com o que obtivemos.
    // 'esperado' é o valor que queremos que o método retorne nesse cenário.
    // 'obtido'   é o valor que o método realmente retornou.
    static void checar(String descricao, boolean esperado, boolean obtido) {
        if (esperado == obtido) {
            System.out.println("  [PASSOU] " + descricao);
        } else {
            System.out.println("  [FALHOU] " + descricao
                + " (esperado: " + esperado + ", obtido: " + obtido + ")");
        }
    }

    static void testarCpfValidator() {
        System.out.println("=== CpfValidator ===");

        // Casos que devem retornar TRUE (CPFs válidos)
        checar("CPF válido com pontuação",     true,  CpfValidator.validateCpf("529.982.247-25"));
        checar("CPF válido só números",        true,  CpfValidator.validateCpf("52998224725"));

        // Casos que devem retornar FALSE (CPFs inválidos)
        checar("CPF nulo",                     false, CpfValidator.validateCpf(null));
        checar("CPF curto demais",             false, CpfValidator.validateCpf("123.456.789"));
        checar("CPF com todos dígitos iguais", false, CpfValidator.validateCpf("111.111.111-11"));
        checar("CPF com dígitos verificadores errados", false, CpfValidator.validateCpf("529.982.247-00"));

        System.out.println();
    }

    static void testarHasher() {
        System.out.println("=== Hasher ===");

        String hash = Hasher.hash("1234");

        // Verificamos a estrutura do hash gerado
        checar("hash não é nulo",                         true,  hash != null);
        checar("hash tem o prefixo bcrypt ($2a$12$)",     true,  hash.startsWith("$2a$12$"));

        // Verificamos que a função verify funciona corretamente
        checar("verify com o PIN correto retorna true",   true,  Hasher.verify("1234", hash));
        checar("verify com PIN errado retorna false",     false, Hasher.verify("9999", hash));
        checar("verify com null retorna false",           false, Hasher.verify(null, hash));

        // Prova visual de que o salt muda a cada hash (mesmo input, resultado diferente)
        String outroHash = Hasher.hash("1234");
        checar("dois hashes do mesmo PIN são strings diferentes (salt diferente)",
               true, !hash.equals(outroHash));

        System.out.println();
    }

    static void testarUser() {
        System.out.println("=== User ===");

        // --- Caminho feliz: dados válidos ---
        // Usamos try/catch porque o construtor lança exceção se algo for inválido.
        // Se não lançar, chegamos no bloco 'try' e o teste passa.
        // Se lançar quando não deveria, caímos no 'catch' e marcamos como falhou.
        try {
            User u = new User("u1", "João Silva", "529.982.247-25");
            checar("criação com dados válidos",         true, true);
            checar("CPF armazenado sem pontuação",      true, u.getCpf().equals("52998224725"));
        } catch (Exception e) {
            checar("criação com dados válidos",         true, false);
        }

        // --- Caminhos de erro: o construtor DEVE lançar exceção ---
        // Aqui a lógica se inverte: se o código lançar a exceção, o teste PASSA
        // (porque era exatamente o que esperávamos). Se não lançar, FALHA.
        try {
            new User(null, "João Silva", "529.982.247-25");
            checar("userId nulo deve lançar exceção",   true, false); // chegou aqui = não lançou = falhou
        } catch (IllegalArgumentException e) {
            checar("userId nulo deve lançar exceção",   true, true);  // lançou = correto = passou
        }

        try {
            new User("u1", null, "529.982.247-25");
            checar("nome nulo deve lançar exceção",     true, false);
        } catch (IllegalArgumentException e) {
            checar("nome nulo deve lançar exceção",     true, true);
        }

        try {
            new User("u1", "João Silva", "000.000.000-00");
            checar("CPF inválido deve lançar exceção",  true, false);
        } catch (IllegalArgumentException e) {
            checar("CPF inválido deve lançar exceção",  true, true);
        }

        System.out.println();
    }

    static void testarAccount() {
        System.out.println("=== Account ===");

        User user = new User("u1", "João Silva", "529.982.247-25");
        Account conta = new Account(user, "ACC-001", "1234");

        // --- Estado inicial ---
        // compareTo é o jeito correto de comparar BigDecimal.
        // Não usamos == nem .equals() para valores monetários.
        // compareTo retorna 0 quando os dois valores são iguais.
        checar("saldo inicial é zero",   true,  conta.getBalance().compareTo(BigDecimal.ZERO) == 0);
        checar("extrato inicial vazio",  true,  conta.getExtract().isEmpty());
        checar("PIN correto aceito",     true,  conta.verifyPin("1234"));
        checar("PIN errado rejeitado",   false, conta.verifyPin("0000"));

        // --- Depósito ---
        conta.deposit(new BigDecimal("500.00"));
        checar("saldo após depósito R$500",      true, conta.getBalance().compareTo(new BigDecimal("500.00")) == 0);
        checar("extrato registrou 1 transação",  true, conta.getExtract().size() == 1);

        // --- Saque com saldo suficiente ---
        boolean sacou = conta.tryWithdraw(new BigDecimal("200.00"));
        checar("saque de R$200 retorna true",    true,  sacou);
        checar("saldo após saque é R$300",       true,  conta.getBalance().compareTo(new BigDecimal("300.00")) == 0);
        checar("extrato registrou 2 transações", true,  conta.getExtract().size() == 2);

        // --- Saque com saldo insuficiente ---
        boolean sacouDemais = conta.tryWithdraw(new BigDecimal("999.00"));
        checar("saque sem saldo retorna false",                     false, sacouDemais);
        checar("saldo não mudou após saque negado",                 true,  conta.getBalance().compareTo(new BigDecimal("300.00")) == 0);
        checar("extrato ainda tem só 2 entradas (saque negado não registra)", true, conta.getExtract().size() == 2);

        System.out.println();
    }

    static void testarATM() {
        System.out.println("=== ATM ===");

        ATM atm = new ATM();
        User joao = new User("u1", "João Silva", "529.982.247-25");
        User maria = new User("u2", "Maria Souza", "295.379.955-93");

        // --- Criar contas ---
        atm.criarConta(joao, "ACC-001", "1111");
        atm.criarConta(maria, "ACC-002", "2222");
        checar("duas contas criadas sem erro", true, true);

        // Tentar criar conta com ID repetido deve lançar exceção
        try {
            atm.criarConta(joao, "ACC-001", "1111");
            checar("ID duplicado deve lançar exceção", true, false);
        } catch (IllegalArgumentException e) {
            checar("ID duplicado deve lançar exceção", true, true);
        }

        // --- Sessão: login e logoff ---
        checar("sem login, estaLogado é false",          false, atm.estaLogado());
        checar("login com dados corretos retorna true",  true,  atm.login("ACC-001", "1111"));
        checar("após login, estaLogado é true",          true,  atm.estaLogado());
        checar("login com PIN errado retorna false",     false, atm.login("ACC-001", "9999"));
        checar("login com conta inexistente retorna false", false, atm.login("ACC-999", "1111"));

        atm.logoff();
        checar("após logoff, estaLogado é false",        false, atm.estaLogado());

        // --- Operação sem login deve lançar exceção ---
        // IllegalStateException porque o problema é o estado do ATM, não o argumento.
        try {
            atm.depositar(new BigDecimal("100.00"));
            checar("depositar sem login deve lançar exceção", true, false);
        } catch (IllegalStateException e) {
            checar("depositar sem login deve lançar exceção", true, true);
        }

        // --- Depósito e saque via ATM ---
        atm.login("ACC-001", "1111");
        atm.depositar(new BigDecimal("1000.00"));
        checar("saldo após depósito é R$1000", true,
            atm.verSaldo().compareTo(new BigDecimal("1000.00")) == 0);

        boolean sacou = atm.sacar(new BigDecimal("300.00"));
        checar("saque de R$300 retorna true",  true,  sacou);
        checar("saldo após saque é R$700",     true,
            atm.verSaldo().compareTo(new BigDecimal("700.00")) == 0);

        boolean sacouDemais = atm.sacar(new BigDecimal("999.00"));
        checar("saque sem saldo retorna false", false, sacouDemais);
        checar("saldo não mudou após saque negado", true,
            atm.verSaldo().compareTo(new BigDecimal("700.00")) == 0);

        // --- Transferência ---
        boolean transferiu = atm.transferir("ACC-002", new BigDecimal("200.00"));
        checar("transferência de R$200 retorna true", true, transferiu);
        checar("saldo da conta origem caiu para R$500", true,
            atm.verSaldo().compareTo(new BigDecimal("500.00")) == 0);

        // Verificar saldo da conta destino fazendo login nela
        atm.logoff();
        atm.login("ACC-002", "2222");
        checar("saldo da conta destino é R$200", true,
            atm.verSaldo().compareTo(new BigDecimal("200.00")) == 0);
        atm.logoff();

        // Transferência para si mesmo deve lançar exceção
        atm.login("ACC-001", "1111");
        try {
            atm.transferir("ACC-001", new BigDecimal("10.00"));
            checar("transferir para si mesmo deve lançar exceção", true, false);
        } catch (IllegalArgumentException e) {
            checar("transferir para si mesmo deve lançar exceção", true, true);
        }
        atm.logoff();

        // --- Desativar conta ---
        atm.desativarConta("ACC-002");
        checar("login em conta desativada retorna false", false,
            atm.login("ACC-002", "2222"));

        System.out.println();
    }
}