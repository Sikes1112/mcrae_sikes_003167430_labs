package Model;

import java.util.ArrayList;

public class AccountDirectory {

    private ArrayList<Account> accounts;

    public AccountDirectory() {
        this.accounts = new ArrayList<>();
    }

    public ArrayList<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(ArrayList<Account> accounts) {
        this.accounts = accounts;
    }

    public Account addNewAccount() {
        Account newAccount = new Account();
        accounts.add(newAccount);
        return newAccount;
    }

    public void deleteAccount(Account account) {
        accounts.remove(account);
    }

    public Account searchAccount(String accountNumber) {
        for (Account account : accounts) {
            if (account.getAccountNumber().contains(accountNumber)) {
                return account;
            }
        }
        return null;
    }
}
