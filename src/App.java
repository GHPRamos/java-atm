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
    private String fullName;

    public String getFullName() {
        return this.fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    private String cpf;

    public String getCpf() {
        return this.cpf;
    }

    private int accountId;

    public int getAccountId() {
        return this.accountId;
    }

    private String pinHash;

    public boolean verifyPin(String inputPin) {
        if (Hasher.hash(inputPin).equals(this.pinHash)) {
            return true;
        }
        return false;
    }

    private double balance;

    public double getBalance() {
        return this.balance;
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

    public User(String fullName, String cpf, int accountId, String pin) {
        this.fullName = fullName;
        this.cpf = cpf;
        this.accountId = accountId;
        this.pinHash = Hasher.hash(pin);
        this.balance = 0;
    }

}

public class App {
    public static void main(String[] args) {
        
        System.out.println("ATM");

    }
}