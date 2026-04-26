class Hasher {
    public static String hash(String input) {
        String output = input+1; // Don't forget to implement the actual hashing here pal
        return output;
    }
}

class CpfValidator {
    public static boolean validateCpf(String input) {
        if (input.equals("valid.cpf")) { // Don't forget the whole validator logic here brotha
            return true;
        }
        return false;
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
        this.fullName = fullName;
        this.cpf = cpf;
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
        if (Hasher.hash(inputPin).equals(this.pinHash)) {
            return true;
        }
        return false;
    }
    public boolean deposit(double depositValue) {
        if (depositValue > 0) {
            this.balance += depositValue;
            return true;
        }
        return false;
    }
    public boolean tryWithdraw(double withdrawValue) {
        if (balance >= withdrawValue && withdrawValue > 0) {
            this.balance -= withdrawValue;
            return true;
        }
        return false;
    }
}

public class App {
    public static void main(String[] args) {
        
        System.out.println("ATM");

    }
}