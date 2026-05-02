import java.math.BigDecimal;
import java.math.RoundingMode;

class Hasher {
    public static String hash(String input) {
        String output = input+1; // Don't forget to implement the actual hashing here pal
        return output;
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

class Account {
    // fields
    private User owner;
    private String accountId;
    private String pinHash;
    private BigDecimal balance;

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
        this.balance = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);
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

    // pin verifier
    public boolean verifyPin(String input) {
        if (input == null) return false;
        return Hasher.hash(input).equals(this.pinHash);
    }

    // balance changing
    public boolean tryDeposit(BigDecimal depositValue) {
        if (depositValue == null || depositValue.scale() > 2 || depositValue.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        this.balance = this.balance.add(depositValue);
        return true;
    }
    public boolean tryWithdraw(BigDecimal withdrawValue) {
        if (withdrawValue == null || withdrawValue.scale() > 2 || withdrawValue.compareTo(BigDecimal.ZERO) <= 0 || balance.compareTo(withdrawValue) < 0) {
        return false; 
        }
        this.balance = this.balance.subtract(withdrawValue);
        return true;
    }
}

public class App {
    public static void main(String[] args) {
        
        System.out.println("ATM");

    }
}