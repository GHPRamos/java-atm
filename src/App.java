class Hasher {
    public static String hash(String input) {
        String output = input+1; // Don't forget to implement the actual hashing here pal
        return output;
    }
}

class CpfValidator {
    public static boolean validateCpf(String input) {
        // format validation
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
            int digit = Character.getNumericValue(input.charAt(i));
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
        boolean validator1MatchesExpected = Character.getNumericValue(input.charAt(9)) == firstExpectedValidatorDigit;
        boolean validator2MatchesExpected = Character.getNumericValue(input.charAt(10)) == secondExpectedValidatorDigit;

        // return
        return validator1MatchesExpected && validator2MatchesExpected;
    }
}

class User {
    // fields
    private String fullName;
    private String cpf;
    private int accountId;
    private String pinHash;
    private double balance;

    // constructor
    public User(String fullName, String cpf, int accountId, String pin) {
        if (!CpfValidator.validateCpf(cpf)) {
            throw new IllegalArgumentException("Invalid CPF");
        }
        this.fullName = fullName;
        this.cpf = cpf.replaceAll("\\D", "");
        this.accountId = accountId;
        this.pinHash = Hasher.hash(pin);
        this.balance = 0;
    }

    // getters
    public String getFullName() {
        return this.fullName;
    }
    public String getCpf() {
        return this.cpf;
    }
    public int getAccountId() {
        return this.accountId;
    }
    public double getBalance() {
        return this.balance;
    }

    // setters
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // business methods
    public boolean verifyPin(String inputPin) {
        return Hasher.hash(inputPin).equals(this.pinHash);
    }
    public boolean deposit(double depositValue) {
        if (depositValue <= 0) {
            return false;
        }
        this.balance += depositValue;
        return true;
    }
    public boolean tryWithdraw(double withdrawValue) {
        if (withdrawValue <= 0 || balance < withdrawValue) {
        return false; 
        }
        this.balance -= withdrawValue;
        return true;
    }
}

public class App {
    public static void main(String[] args) {
        
        System.out.println("ATM");

    }
}