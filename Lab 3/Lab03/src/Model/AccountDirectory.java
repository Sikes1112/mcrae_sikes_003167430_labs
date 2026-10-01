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
}
