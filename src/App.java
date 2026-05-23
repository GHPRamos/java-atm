import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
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

public class App {
    public static void main(String[] args) {
        System.out.println("=== Teste do Hasher com bcrypt ===\n");

        String pin = "1234";
        String hash1 = Hasher.hash(pin);
        String hash2 = Hasher.hash(pin);

        System.out.println("PIN original : " + pin);
        System.out.println("Hash 1       : " + hash1);
        System.out.println("Hash 2       : " + hash2);
        System.out.println("Hash 1 == Hash 2? " + hash1.equals(hash2)); // false — salts diferentes
        System.out.println();

        System.out.println("verify(\"1234\", hash1) = " + Hasher.verify("1234", hash1)); // true
        System.out.println("verify(\"9999\", hash1) = " + Hasher.verify("9999", hash1)); // false
        System.out.println();

        System.out.println("=== Teste da Account ===\n");
        User user = new User("u1", "João Silva", "529.982.247-25");
        Account conta = new Account(user, "ACC-001", "1234");
        System.out.println("verifyPin(\"1234\") = " + conta.verifyPin("1234")); // true
        System.out.println("verifyPin(\"0000\") = " + conta.verifyPin("0000")); // false
    }
}