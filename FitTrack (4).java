import java.util.Scanner;

// Team 27 - FitTrack: beginner console version.
// Data and account locks last only until the program closes. No files or backups.
// Demo passwords are plain text. Do not use real passwords or customer records.
// Renewals count annual periods; this version does not calculate expiry dates.
public class FitTrack {
    static Scanner input = new Scanner(System.in);
    static String[] branches = {"Heliopolis", "Maadi", "Tagamo3"};
    static int[] prices = {26000, 23000, 18000};
    static String[] users = new String[20], passwords = new String[20];
    static int[] roles = new int[20], staffBranch = new int[20], attempts = new int[20];
    static int staffCount = 3, current = -1;
    static String[] names = new String[100], phones = new String[100];
    static int[] branch = new int[100], years = new int[100], due = new int[100];
    static String[] memberPasswords = new String[100];
    static int[] memberAttempts = new int[100];
    static int memberCount = 0;
    static String[] receipts = new String[200];
    static int[] paymentMember = new int[200], amounts = new int[200];
    static int paymentCount = 0;

    public static void main(String[] args) {
        // Roles: 1 = owner, 2 = manager, 3 = receptionist.
        users[0] = "owner"; users[1] = "manager"; users[2] = "reception";
        for (int i = 0; i < 3; i++) {
            passwords[i] = "Gym12345";
            roles[i] = i + 1;
            staffBranch[i] = 0;
        }
        System.out.println("FITTRACK - Classroom demo (records reset when closed)");
        boolean running = true;
        while (running) {
            System.out.println("\n1. Staff Login\n2. Member Login\n3. Exit");
            int choice = number("Choice: ", 1, 3);
            if (choice == 3) running = false;
            else if (choice == 1) {
                if (login()) menu();
            } else {
                int member = memberLogin();
                if (member != -1) memberMenu(member);
            }
        }
        input.close();
    }

    // Reusable validation without try/catch.
    static int number(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (input.hasNextInt()) {
                int value = input.nextInt();
                String rest = input.nextLine().trim();
                if (rest.isEmpty() && value >= min && value <= max) return value;
            } else input.nextLine();
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    static String text(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            if (value.length() >= min && value.length() <= max) return value;
            System.out.println("Enter " + min + " to " + max + " characters.");
        }
    }

    static String promptNewPassword() {
        while (true) {
            String password = text("New password (8-40 characters, no spaces): ", 8, 40);
            if (password.contains(" ")) {
                System.out.println("Password cannot contain spaces.");
                continue;
            }
            String confirm = text("Confirm password: ", 8, 40);
            if (!password.equals(confirm)) {
                System.out.println("Passwords do not match. Try again.");
                continue;
            }
            return password;
        }
    }

    static int findUser(String username) {
        for (int i = 0; i < staffCount; i++) {
            if (users[i].equalsIgnoreCase(username)) return i;
        }
        return -1;
    }

    static boolean login() {
        int user = findUser(text("Username: ", 1, 20));
        String password = text("Password (visible in console): ", 1, 40);
        if (user >= 0 && attempts[user] < 3) {
            if (passwords[user].equals(password)) {
                attempts[user] = 0;
                current = user;
                System.out.println("Login successful.");
                return true;
            }
            attempts[user]++;
        }
        System.out.println("Login failed. Check your details or contact the owner.");
        return false;
    }

    // Members log in separately from staff and cannot choose another member's ID.
    static int memberLogin() {
        String mobile = phone();
        String password = text("Password (visible in console): ", 1, 40);
        int member = -1;
        for (int i = 0; i < memberCount; i++) {
            if (phones[i].equals(mobile)) member = i;
        }
        if (member != -1 && memberAttempts[member] < 3) {
            if (memberPasswords[member].equals(password)) {
                memberAttempts[member] = 0;
                System.out.println("Member login successful.");
                return member;
            }
            memberAttempts[member]++;
        }
        System.out.println("Login failed. Check your details or contact the owner.");
        return -1;
    }

    static void memberMenu(int member) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\nMEMBER MENU - " + names[member]);
            System.out.println("1. My Membership\n2. My Payments and Balance\n3. Logout");
            int choice = number("Choice: ", 1, 3);
            if (choice == 1) {
                System.out.println("Member ID: " + (member + 1) + " | Name: " + names[member]);
                System.out.println("Phone: " + phones[member] + " | Branch: " + branches[branch[member]]);
                System.out.println("Annual periods purchased: " + years[member]);
                System.out.println("Outstanding: EGP " + due[member]);
                System.out.println("Your membership details have been displayed. Thank you!");
            } else if (choice == 2) {
                System.out.println("Outstanding: EGP " + due[member]);
                showPayments(member);
            } else {
                loggedIn = false;
                System.out.println("You have logged out successfully. Thank you for using FitTrack!");
            }
            if (loggedIn) System.out.println("Press Enter to return to the member menu...");
            else System.out.println("Press Enter to return to the login screen...");
            input.nextLine();
        }
    }

    static void showPayments(int member) {
        boolean found = false;
        for (int i = 0; i < paymentCount; i++) {
            if (paymentMember[i] == member) {
                System.out.println(receipts[i] + " | EGP " + amounts[i]);
                found = true;
            }
        }
        if (!found) System.out.println("No payments recorded.");
        System.out.println("Payment history displayed. Thank you!");
    }

    static void menu() {
        while (current != -1) {
            System.out.println("\n1. Register Member\n2. Manage Membership Plans\n3. Search Member");
            System.out.println("4. Renew Membership\n5. Record / View Payments");
            System.out.println("6. View Admin Reports\n7. Manage Employee Accounts\n8. Logout");
            int choice = number("Choice: ", 1, 8);
            int role = roles[current];
            if ((role == 2 && (choice == 1 || choice == 4 || choice == 5))
                    || (role == 3 && choice == 6) || (role != 1 && choice == 7)) {
                System.out.println("Access denied.");
            } else if (choice == 1) register();
            else if (choice == 2) plans();
            else if (choice == 3) search();
            else if (choice == 4) renew();
            else if (choice == 5) payments();
            else if (choice == 6) reports();
            else if (choice == 7) employees();
            else {
                current = -1;
                System.out.println("You have logged out successfully. Thank you for using FitTrack!");
            }
            if (current == -1) System.out.println("Press Enter to return to the login screen...");
            else System.out.println("Press Enter to return to the main menu...");
            input.nextLine();
        }
    }
    
    static int chooseBranch() {
        System.out.println("1. Heliopolis\n2. Maadi\n3. Tagamo3");
        return number("Branch: ", 1, 3) - 1;
    }

    static String phone() {
        while (true) {
            String value = text("Egyptian mobile number: ", 11, 11);
            boolean valid = value.startsWith("010") || value.startsWith("011")
                    || value.startsWith("012") || value.startsWith("015");
            for (int i = 0; i < value.length(); i++) {
                if (value.charAt(i) < '0' || value.charAt(i) > '9') valid = false;
            }
            if (valid) return value;
            System.out.println("Use 11 digits starting with 010, 011, 012 or 015.");
        }
    }

    static boolean allowed(int member) {
        return roles[current] == 1 || branch[member] == staffBranch[current];
    }

    static int selectMember() {
        int member = number("Member ID: ", 1, 100) - 1;
        if (member < memberCount && allowed(member)) return member;
        System.out.println("Member not found or unavailable.");
        return -1;
    }

    static void register() {
        if (memberCount == names.length) {
            System.out.println("Member limit reached.");
            return;
        }
        String name = text("Member name: ", 2, 50);
        String mobile = phone();
        for (int i = 0; i < memberCount; i++) {
            if (phones[i].equals(mobile)) {
                System.out.println("This phone is already registered.");
                return;
            }
        }
        int selectedBranch = staffBranch[current];
        if (roles[current] == 1) selectedBranch = chooseBranch();
        System.out.println(branches[selectedBranch] + " annual plan: EGP " + prices[selectedBranch]);
        if (number("1. Confirm plan  2. Cancel: ", 1, 2) == 2) return;
        System.out.println("Member: create your login password (visible in console).");
        String password = promptNewPassword();
        memberPasswords[memberCount] = password;
        names[memberCount] = name;
        phones[memberCount] = mobile;
        branch[memberCount] = selectedBranch;
        years[memberCount] = 1;
        due[memberCount] = prices[selectedBranch];
        memberCount++;
        System.out.println("Member ID: " + memberCount);
        System.out.println("Please record the payment using option 5.");
        System.out.println("Member registered successfully!");
        System.out.println("Thank you for registering a new member!");
        System.out.println("You can log in using your phone number and password.");
    }

    static void plans() {
        for (int i = 0; i < 3; i++) {
            System.out.println(branches[i] + " annual plan: EGP " + prices[i]);
        }
        if (roles[current] == 1 && number("1. Change price  2. Back: ", 1, 2) == 1) {
            int selectedBranch = chooseBranch();
            prices[selectedBranch] = number("New annual price (whole EGP): ", 1, 1000000);
            System.out.println("The new price applies to future registrations and renewals.");
            System.out.println("Membership plan updated successfully. Thank you!");
        } else {
            System.out.println("Membership plans displayed successfully. Thank you!");
        }
    }

    static void search() {
        int member = -1;
        if (number("1. Search by ID  2. Search by phone: ", 1, 2) == 1) member = selectMember();
        else {
            String mobile = phone();
            for (int i = 0; i < memberCount; i++) {
                if (phones[i].equals(mobile) && allowed(i)) member = i;
            }
            if (member == -1) System.out.println("Member not found or unavailable.");
        }
        if (member == -1) return;
        System.out.println("ID: " + (member + 1) + " | " + names[member] + " | " + phones[member]);
        System.out.println("Branch: " + branches[branch[member]] + " | Annual periods purchased: " + years[member]);
        System.out.println("Member found successfully. Thank you!");
    }

    static void renew() {
        int member = selectMember();
        if (member == -1) return;
        if (due[member] != 0) {
            System.out.println("Pay the outstanding balance before renewal.");
            return;
        }
        System.out.println("One additional annual period: EGP " + prices[branch[member]]);
        if (number("1. Confirm renewal  2. Cancel: ", 1, 2) == 2) return;
        years[member]++;
        due[member] = prices[branch[member]];
        System.out.println("Please record the payment using option 5.");
        System.out.println("Thank you for renewing the membership!");
    }

    static void payments() {
        int choice = number("1. Record payment  2. View payments: ", 1, 2);
        int member = selectMember();
        if (member == -1) return;
        System.out.println("Outstanding: EGP " + due[member]);
        if (choice == 2) {
            showPayments(member);
        } else {
            if (paymentCount == receipts.length || due[member] == 0) {
                System.out.println("No balance due or payment limit reached.");
                return;
            }
            String reference = text("Receipt reference: ", 1, 30);
            for (int i = 0; i < paymentCount; i++) {
                if (receipts[i].equalsIgnoreCase(reference)) {
                    System.out.println("Duplicate transaction rejected.");
                    return;
                }
            }
            int amount = number("Amount (whole EGP): ", 1, due[member]);
            receipts[paymentCount] = reference;
            paymentMember[paymentCount] = member;
            amounts[paymentCount] = amount;
            paymentCount++;
            due[member] -= amount;
            System.out.println("Outstanding: EGP " + due[member]);
            System.out.println("Thank you! Your payment has been recorded successfully.");
        }
    }

    // Recursion: add one payment, then process the remaining payments.
    static int totalPayments(int index, int selectedBranch) {
        if (index == paymentCount) return 0;
        int amount = 0;
        if (branch[paymentMember[index]] == selectedBranch) amount = amounts[index];
        return amount + totalPayments(index + 1, selectedBranch);
    }

    static void reports() {
        for (int b = 0; b < 3; b++) {
            if (roles[current] == 1 || staffBranch[current] == b) {
                int count = 0, balance = 0;
                for (int i = 0; i < memberCount; i++) {
                    if (branch[i] == b) { count++; balance += due[i]; }
                }
                System.out.println(branches[b] + " | Members: " + count);
                if (roles[current] == 1) {
                    System.out.println("Received: EGP " + totalPayments(0, b) + " | Outstanding: EGP " + balance);
                }
            }
        }
        System.out.println("Reports displayed successfully. Thank you!");
    }

    static void employees() {
        int choice = number("1. Add employee  2. List employees  3. Unlock employee  4. Back  5. Unlock member: ", 1, 5);
        if (choice == 1) {
            if (staffCount == users.length) { System.out.println("Employee limit reached."); return; }
            String username = text("New username: ", 3, 20);
            if (findUser(username) != -1) { System.out.println("Username already used."); return; }
            String password = promptNewPassword();
            int role = number("2. Manager  3. Receptionist: ", 2, 3);
            int selectedBranch = chooseBranch();
            users[staffCount] = username;
            passwords[staffCount] = password; // Passwords do not need to be unique.
            roles[staffCount] = role;
            staffBranch[staffCount] = selectedBranch;
            staffCount++;
            System.out.println("Employee account created successfully. Thank you!");
        } else if (choice == 2) {
            for (int i = 0; i < staffCount; i++) {
                System.out.println(users[i] + " | Role: " + roles[i] + " (1 owner, 2 manager, 3 receptionist)"
                                             + " | Failed attempts: " + attempts[i]);
            }
            System.out.println("Employee list displayed. Thank you!");
        } else if (choice == 5) {
            int member = selectMember();
            if (member != -1) {
                memberAttempts[member] = 0;
                System.out.println("Member account unlocked successfully.");
            }
        } else if (choice == 3) {   
            int employee = findUser(text("Employee username: ", 1, 20));
            if (employee == -1) System.out.println("Account not found.");
            else {
                attempts[employee] = 0;
                System.out.println("Employee account unlocked successfully. Thank you!");
            }
        }
    }
}
