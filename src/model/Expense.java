package model;

import java.util.List;
import java.util.Map;

public class Expense {
    private final String description;
    private final double amount;
    private final Map<User, Double> paidBy; // Multiple payers supported
    private final List<User> participants;
    private final SplitType splitType;
    private final Map<User, Double> splits;

    public Expense(String description, double amount, Map<User, Double> paidBy,
                   List<User> participants, SplitType splitType,
                   Map<User, Double> splits) {
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.participants = participants;
        this.splitType = splitType;
        this.splits = splits;
    }

    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public Map<User, Double> getPaidBy() { return paidBy; }
    public List<User> getParticipants() { return participants; }
    public SplitType getSplitType() { return splitType; }
    public Map<User, Double> getSplits() { return splits; }
}