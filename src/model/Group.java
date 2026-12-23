package model;

import java.util.*;

public class Group {
    private final String id;
    private final String name;
    private final List<User> members = new ArrayList<>();
    private final List<Expense> expenses = new ArrayList<>();
    private final Map<User, Double> balanceSheet = new HashMap<>();

    public Group(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<User> getMembers() { return members; }
    public List<Expense> getExpenses() { return expenses; }
    public Map<User, Double> getBalanceSheet() { return balanceSheet; }

    public boolean addMember(User user) {
        if (members.contains(user)) {
            return false;
        }
        members.add(user);
        balanceSheet.putIfAbsent(user, 0.0);
        return true;
    }

    public boolean hasMember(User user) {
        return members.contains(user);
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
        // Add each payer's contribution to their balance
        for (Map.Entry<User, Double> entry : expense.getPaidBy().entrySet()) {
            User payer = entry.getKey();
            balanceSheet.put(payer, balanceSheet.getOrDefault(payer, 0.0) + entry.getValue());
        }
        // Subtract each participant's share from their balance
        for (Map.Entry<User, Double> entry : expense.getSplits().entrySet()) {
            User u = entry.getKey();
            balanceSheet.put(u, balanceSheet.getOrDefault(u, 0.0) - entry.getValue());
        }
    }
}