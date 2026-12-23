import model.SplitType;
import service.ExpenseManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ExpenseManager manager = new ExpenseManager();

        while (true) {
            System.out.println("\n=== Expense Splitter ===");
            System.out.println("1. Add User");
            System.out.println("2. Create Group");
            System.out.println("3. List Groups");
            System.out.println("4. Add Expense to Group");
            System.out.println("5. View Group Balances");
            System.out.println("6. Show Group Simplified Settlements");
            System.out.println("7. Exit");
            System.out.print("Select an option: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number (1-7)!");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter User ID (e.g. u1): ");
                    String id = scanner.nextLine().trim();
                    System.out.print("Enter User Name: ");
                    String name = scanner.nextLine().trim();
                    manager.addUser(id, name);
                }
                case 2 -> {
                    System.out.print("Enter Group ID (e.g. g1): ");
                    String gId = scanner.nextLine().trim();
                    System.out.print("Enter Group Name (e.g. Goa Trip): ");
                    String gName = scanner.nextLine().trim();
                    System.out.print("Enter member User IDs (comma-separated, e.g. u1,u2,u3): ");
                    String[] mIds = scanner.nextLine().trim().split(",");
                    List<String> memberIds = Arrays.stream(mIds)
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .toList();
                    manager.createGroup(gId, gName, memberIds);
                }
                case 3 -> manager.listGroups();
                case 4 -> {
                    System.out.print("Enter Group ID: ");
                    String groupId = scanner.nextLine().trim();
                    System.out.print("Enter expense description (e.g. Feast): ");
                    String desc = scanner.nextLine().trim();

                    double amount;
                    try {
                        System.out.print("Enter total amount (Rs.): ");
                        amount = Double.parseDouble(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid amount!");
                        break;
                    }

                    System.out.print("Paid by (single ID like u1, OR multiple like u1:400,u2:400,u3:200): ");
                    String paidInput = scanner.nextLine().trim();
                    Map<String, Double> paidByMap = new HashMap<>();
                    boolean validPayers = true;

                    if (paidInput.contains(":")) {
                        String[] entries = paidInput.split(",");
                        for (String entry : entries) {
                            String[] parts = entry.trim().split(":");
                            if (parts.length != 2) {
                                System.out.println("Invalid format! Use u1:400,u2:600");
                                validPayers = false;
                                break;
                            }
                            try {
                                paidByMap.put(parts[0].trim(), Double.parseDouble(parts[1].trim()));
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid paid amount for: " + parts[0].trim());
                                validPayers = false;
                                break;
                            }
                        }
                    } else {
                        paidByMap.put(paidInput, amount);
                    }
                    if (!validPayers) break;

                    System.out.print("Enter participant IDs (comma-separated, e.g. u1,u2,u3,u4): ");
                    String[] pIds = scanner.nextLine().trim().split(",");
                    List<String> participantIds = Arrays.stream(pIds)
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .toList();

                    System.out.print("Enter split type (EQUAL / EXACT / PERCENTAGE): ");
                    SplitType splitType;
                    try {
                        splitType = SplitType.valueOf(scanner.nextLine().trim().toUpperCase());
                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid split type!");
                        break;
                    }

                    List<Double> values = new ArrayList<>();
                    if (splitType == SplitType.EXACT || splitType == SplitType.PERCENTAGE) {
                        System.out.print("Enter comma-separated values (" + participantIds.size() + " values): ");
                        String[] valStrs = scanner.nextLine().trim().split(",");
                        try {
                            for (String s : valStrs) {
                                if (!s.trim().isEmpty()) {
                                    values.add(Double.parseDouble(s.trim()));
                                }
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Values must be valid numbers!");
                            break;
                        }
                    }

                    manager.addExpenseToGroup(groupId, desc, amount, paidByMap, participantIds, splitType, values);
                }
                case 5 -> {
                    System.out.print("Enter Group ID: ");
                    manager.showGroupBalances(scanner.nextLine().trim());
                }
                case 6 -> {
                    System.out.print("Enter Group ID: ");
                    manager.showGroupSettlements(scanner.nextLine().trim());
                }
                case 7 -> {
                    System.out.println("Goodbye! Thank you for using Expense Splitter.");
                    scanner.close();
                    return;
                }
                default -> System.out.println("Please select an option between 1 and 7!");
            }
        }
    }
}