package service;

import model.Expense;
import model.Group;
import model.SplitType;
import model.User;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileStorage {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.csv";
    private static final String GROUPS_FILE = DATA_DIR + "/groups.csv";
    private static final String EXPENSES_FILE = DATA_DIR + "/expenses.csv";

    public static void saveAll(Map<String, User> users, Map<String, Group> groups) {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));

            // 1. Save users
            try (PrintWriter out = new PrintWriter(new FileWriter(USERS_FILE))) {
                for (User u : users.values()) {
                    out.println(escape(u.getId()) + "," + escape(u.getName()));
                }
            }

            // 2. Save groups
            try (PrintWriter out = new PrintWriter(new FileWriter(GROUPS_FILE))) {
                for (Group g : groups.values()) {
                    StringBuilder memberIds = new StringBuilder();
                    for (int i = 0; i < g.getMembers().size(); i++) {
                        if (i > 0) memberIds.append(";");
                        memberIds.append(g.getMembers().get(i).getId());
                    }
                    out.println(escape(g.getId()) + "," + escape(g.getName()) + "," + memberIds);
                }
            }

            // 3. Save expenses
            try (PrintWriter out = new PrintWriter(new FileWriter(EXPENSES_FILE))) {
                for (Group g : groups.values()) {
                    for (Expense e : g.getExpenses()) {
                        String paidByStr = mapToString(e.getPaidBy());
                        String splitsStr = mapToString(e.getSplits());
                        StringBuilder partStr = new StringBuilder();
                        for (int i = 0; i < e.getParticipants().size(); i++) {
                            if (i > 0) partStr.append(";");
                            partStr.append(e.getParticipants().get(i).getId());
                        }
                        out.println(String.join(",",
                                escape(g.getId()),
                                escape(e.getDescription()),
                                String.valueOf(e.getAmount()),
                                paidByStr,
                                partStr.toString(),
                                e.getSplitType().name(),
                                splitsStr
                        ));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    public static void loadAll(Map<String, User> users, Map<String, Group> groups) {
        // 1. Load users
        Path usersPath = Paths.get(USERS_FILE);
        if (Files.exists(usersPath)) {
            try (BufferedReader br = Files.newBufferedReader(usersPath)) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",", -1);
                    if (parts.length >= 2) {
                        String id = unescape(parts[0]);
                        String name = unescape(parts[1]);
                        users.put(id, new User(id, name));
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading users: " + e.getMessage());
            }
        }

        // 2. Load groups
        Path groupsPath = Paths.get(GROUPS_FILE);
        if (Files.exists(groupsPath)) {
            try (BufferedReader br = Files.newBufferedReader(groupsPath)) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",", -1);
                    if (parts.length >= 3) {
                        String gId = unescape(parts[0]);
                        String gName = unescape(parts[1]);
                        Group g = new Group(gId, gName);
                        if (!parts[2].isEmpty()) {
                            for (String mId : parts[2].split(";")) {
                                User u = users.get(mId);
                                if (u != null) g.addMember(u);
                            }
                        }
                        groups.put(gId, g);
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading groups: " + e.getMessage());
            }
        }

        // 3. Load expenses
        Path expensesPath = Paths.get(EXPENSES_FILE);
        if (Files.exists(expensesPath)) {
            try (BufferedReader br = Files.newBufferedReader(expensesPath)) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",", -1);
                    if (parts.length >= 7) {
                        Group g = groups.get(unescape(parts[0]));
                        if (g == null) continue;
                        String desc = unescape(parts[1]);
                        double amount = Double.parseDouble(parts[2]);
                        Map<User, Double> paidBy = stringToMap(parts[3], users);
                        List<User> participants = new ArrayList<>();
                        if (!parts[4].isEmpty()) {
                            for (String pId : parts[4].split(";")) {
                                User u = users.get(pId);
                                if (u != null) participants.add(u);
                            }
                        }
                        SplitType splitType = SplitType.valueOf(parts[5]);
                        Map<User, Double> splits = stringToMap(parts[6], users);

                        g.addExpense(new Expense(desc, amount, paidBy, participants, splitType, splits));
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading expenses: " + e.getMessage());
            }
        }

        if (!users.isEmpty() || !groups.isEmpty()) {
            System.out.println("Previous data loaded successfully from 'data/' folder.");
        }
    }

    private static String mapToString(Map<User, Double> map) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (Map.Entry<User, Double> entry : map.entrySet()) {
            if (i++ > 0) sb.append(";");
            sb.append(entry.getKey().getId()).append(":").append(entry.getValue());
        }
        return sb.toString();
    }

    private static Map<User, Double> stringToMap(String str, Map<String, User> users) {
        Map<User, Double> map = new HashMap<>();
        if (str == null || str.isEmpty()) return map;
        for (String entry : str.split(";")) {
            String[] kv = entry.split(":");
            if (kv.length == 2) {
                User u = users.get(kv[0]);
                if (u != null) {
                    map.put(u, Double.parseDouble(kv[1]));
                }
            }
        }
        return map;
    }

    // Simple escape for commas in names/descriptions
    private static String escape(String s) {
        return s.replace(",", "\\,");
    }

    private static String unescape(String s) {
        return s.replace("\\,", ",");
    }
}