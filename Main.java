import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);
    static BankService bank = new BankService();

    public static void main(String[] args) {
        int choice = -1;

        while (choice != 0) {
            showMenu();
            try {
                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        System.out.print("Enter Account Number: ");
                        String accNo = sc.nextLine();
                        System.out.print("Enter Account Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Initial Deposit: ");
                        double deposit = Double.parseDouble(sc.nextLine());
                        bank.createAccount(accNo, name, deposit);
                        break;
                    case 2:
                        System.out.print("Enter Account Number: ");
                        bank.checkBalance(sc.nextLine());
                        break;
                    case 3:
                        bank.listAccounts();
                        break;
                    case 4:
                        System.out.print("Enter Account Number: ");
                        String depAcc = sc.nextLine();
                        System.out.print("Enter Amount: ");
                        double depAmt = Double.parseDouble(sc.nextLine());
                        bank.deposit(depAcc, depAmt);
                        break;
                    case 5:
                        System.out.print("Enter Account Number: ");
                        String wdAcc = sc.nextLine();
                        System.out.print("Enter Amount: ");
                        double wdAmt = Double.parseDouble(sc.nextLine());
                        bank.withdraw(wdAcc, wdAmt);
                        break;
                    case 6:
                        System.out.print("Enter Source Account: ");
                        String from = sc.nextLine();
                        System.out.print("Enter Destination Account: ");
                        String to = sc.nextLine();
                        System.out.print("Enter Amount: ");
                        double trAmt = Double.parseDouble(sc.nextLine());
                        bank.transfer(from, to, trAmt);
                        break;
                    case 7:
                        System.out.print("Enter Account Number: ");
                        bank.showHistory(sc.nextLine());
                        break;
                    case 0:
                        System.out.println("Thank you for using the Banking Application!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void showMenu() {
        System.out.println();
        System.out.println("====================================");
        System.out.println("        BANKING APPLICATION");
        System.out.println("====================================");
        System.out.println("1. Create Account");
        System.out.println("2. Balance Inquiry");
        System.out.println("3. List Accounts");
        System.out.println("4. Deposit");
        System.out.println("5. Withdraw");
        System.out.println("6. Transfer");
        System.out.println("7. Transaction History");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }
}
