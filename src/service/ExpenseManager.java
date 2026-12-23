package service;

import model.Expense;
import model.Group;
import model.SplitType;
import model.User;

import java.util.*;

public class ExpenseManager {
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Group> groups = new HashMap<>();

    public ExpenseManager() {
        FileStorage.loadAll(users, groups);
    }

    public void addUser(String id, String name) {
        if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty()) {
            System.out.println("User ID and name cannot be empty!");
            return;
        }
        id = id.trim();
        name = name.trim();
        if (users.containsKey(id)) {
            System.out.println("A user with this ID already exists!");
            return;
        }
        users.put(id, new User(id, name));
        System.out.println("User added: " + name + " (" + id + ")");
        FileStorage.saveAll(users, groups);
    }

    public void createGroup(String groupId, String groupName, List<String> memberIds) {
        if (groupId == null || groupId.trim().isEmpty() || groupName == null || groupName.trim().isEmpty()) {
            System.out.println("Group ID and name cannot be empty!");
            return;
        }
        groupId = groupId.trim();
        if (groups.containsKey(groupId)) {
            System.out.println("A group with this ID already exists!");
            return;
        }
        Group group = new Group(groupId, groupName.trim());
        for (String id : memberIds) {
            User u = users.get(id.trim());
            if (u != null) {
                group.addMember(u);
            } else {
                System.out.println("Warning: User not found and skipped: " + id);
            }
        }
        if (group.getMembers().isEmpty()) {
            System.out.println("Group must have at least one valid member!");
            return;
        }
        groups.put(groupId, group);
        System.out.println("Group created: " + group.getName() + " (" + groupId + ")");
        FileStorage.saveAll(users, groups);
    }

    public void listGroups() {
        System.out.println("\n--- All Groups ---");
        if (groups.isEmpty()) {
            System.out.println("No groups created yet.");
            return;
        }
        for (Group g : groups.values()) {
            System.out.println(g.getId() + " : " + g.getName() + " (Members: " + g.getMembers() + ")");
        }
    }

    public boolean addExpenseToGroup(String groupId, String description, double amount,
                                     Map<String, Double> paidByMap, List<String> participantIds,
                                     SplitType splitType, List<Double> values) {
        Group group = groups.get(groupId);
        if (group == null) {
            System.out.println("Group not found: " + groupId);
            return false;
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Amount must be a positive valid number!");
            return false;
        }
        if (paidByMap == null || paidByMap.isEmpty()) {
            System.out.println("At least one payer is required!");
            return false;
        }

        // Validate all payers and sum of paid amounts
        Map<User, Double> paidByUsers = new HashMap<>();
        double totalPaid = 0.0;
        for (Map.Entry<String, Double> entry : paidByMap.entrySet()) {
            String payerId = entry.getKey().trim();
            double paidAmount = entry.getValue();
            User payer = users.get(payerId);
            if (payer == null || !group.hasMember(payer)) {
                System.out.println("Payer must be a valid member of this group: " + payerId);
                return false;
            }
            if (!Double.isFinite(paidAmount) || paidAmount <= 0) {
                System.out.println("Paid amount must be a positive number for: " + payerId);
                return false;
            }
            paidByUsers.put(payer, paidByUsers.getOrDefault(payer, 0.0) + paidAmount);
            totalPaid += paidAmount;
        }

        if (Math.abs(totalPaid - amount) > 0.01) {
            System.out.printf("Sum of paid amounts (%.2f) does not equal total amount (%.2f)!\n", totalPaid, amount);
            return false;
        }

        if (participantIds == null || participantIds.isEmpty()) {
            System.out.println("At least one participant is required!");
            return false;
        }

        List<User> participants = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();
        for (String id : participantIds) {
            id = id.trim();
            if (!seenIds.add(id)) {
                System.out.println("Duplicate participant ID not allowed: " + id);
                return false;
            }
            User u = users.get(id);
            if (u == null || !group.hasMember(u)) {
                System.out.println("Participant must be a valid member of this group: " + id);
                return false;
            }
            participants.add(u);
        }

        Map<User, Double> splits = new HashMap<>();
        int n = participants.size();

        if (splitType == SplitType.EQUAL) {
            double share = Math.round((amount / n) * 100.0) / 100.0;
            double totalDistributed = 0.0;
            for (int i = 0; i < n; i++) {
                double userShare = (i == n - 1) ? Math.round((amount - totalDistributed) * 100.0) / 100.0 : share;
                splits.put(participants.get(i), userShare);
                totalDistributed += userShare;
            }
        } else if (splitType == SplitType.EXACT) {
            if (values == null || values.size() != n) {
                System.out.println("Exact amount must be provided for all participants!");
                return false;
            }
            double sum = 0.0;
            for (double v : values) {
                if (!Double.isFinite(v) || v < 0) {
                    System.out.println("Exact amounts cannot be negative or invalid!");
                    return false;
                }
                sum += v;
            }
            if (Math.abs(sum - amount) > 0.01) {
                System.out.printf("Sum of exact amounts (%.2f) does not equal total amount (%.2f)!\n", sum, amount);
                return false;
            }
            for (int i = 0; i < n; i++) {
                splits.put(participants.get(i), values.get(i));
            }
        } else if (splitType == SplitType.PERCENTAGE) {
            if (values == null || values.size() != n) {
                System.out.println("Percentage must be provided for all participants!");
                return false;
            }
            double sumPercent = 0.0;
            for (double v : values) {
                if (!Double.isFinite(v) || v < 0 || v > 100) {
                    System.out.println("Percentages must be between 0 and 100!");
                    return false;
                }
                sumPercent += v;
            }
            if (Math.abs(sumPercent - 100.0) > 0.01) {
                System.out.printf("Sum of percentages (%.2f%%) must equal 100%%!\n", sumPercent);
                return false;
            }
            double totalDistributed = 0.0;
            for (int i = 0; i < n; i++) {
                double share = (i == n - 1)
                        ? Math.round((amount - totalDistributed) * 100.0) / 100.0
                        : Math.round((amount * values.get(i) / 100.0) * 100.0) / 100.0;
                splits.put(participants.get(i), share);
                totalDistributed += share;
            }
        }

        group.addExpense(new Expense(description, amount, paidByUsers, participants, splitType, splits));
        System.out.println("Expense added to group '" + group.getName() + "': " + description + " (Rs. " + amount + ")");
        FileStorage.saveAll(users, groups);
        return true;
    }

    public void showGroupBalances(String groupId) {
        Group group = groups.get(groupId);
        if (group == null) {
            System.out.println("Group not found: " + groupId);
            return;
        }
        System.out.println("\n--- Balances for " + group.getName() + " ---");
        boolean anyNonZero = false;
        for (Map.Entry<User, Double> entry : group.getBalanceSheet().entrySet()) {
            double bal = Math.round(entry.getValue() * 100.0) / 100.0;
            if (Math.abs(bal) > 0.01) {
                anyNonZero = true;
                if (bal > 0) {
                    System.out.printf("%s gets back: Rs. %.2f\n", entry.getKey().getName(), bal);
                } else {
                    System.out.printf("%s owes: Rs. %.2f\n", entry.getKey().getName(), -bal);
                }
            }
        }
        if (!anyNonZero) {
            System.out.println("All settled up in this group!");
        }
    }

    public void showGroupSettlements(String groupId) {
        Group group = groups.get(groupId);
        if (group == null) {
            System.out.println("Group not found: " + groupId);
            return;
        }
        System.out.println("\n--- Simplified Settlements for " + group.getName() + " ---");
        PriorityQueue<Map.Entry<User, Double>> creditors =
                new PriorityQueue<>((a, b) -> Double.compare(b.getValue(), a.getValue()));
        PriorityQueue<Map.Entry<User, Double>> debtors =
                new PriorityQueue<>((a, b) -> Double.compare(b.getValue(), a.getValue()));

        for (Map.Entry<User, Double> entry : group.getBalanceSheet().entrySet()) {
            double bal = Math.round(entry.getValue() * 100.0) / 100.0;
            if (bal > 0.01) {
                creditors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), bal));
            } else if (bal < -0.01) {
                debtors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), -bal));
            }
        }

        if (creditors.isEmpty() && debtors.isEmpty()) {
            System.out.println("No settlements needed—everyone is settled!");
            return;
        }

        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            Map.Entry<User, Double> creditor = creditors.poll();
            Map.Entry<User, Double> debtor = debtors.poll();

            double settled = Math.min(creditor.getValue(), debtor.getValue());
            System.out.printf("%s pays %s: Rs. %.2f\n",
                    debtor.getKey().getName(), creditor.getKey().getName(), settled);

            double remCredit = Math.round((creditor.getValue() - settled) * 100.0) / 100.0;
            double remDebt = Math.round((debtor.getValue() - settled) * 100.0) / 100.0;

            if (remCredit > 0.01) {
                creditor.setValue(remCredit);
                creditors.add(creditor);
            }
            if (remDebt > 0.01) {
                debtor.setValue(remDebt);
                debtors.add(debtor);
            }
        }
    }
}