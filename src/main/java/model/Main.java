package model;

import ops.UserOps;

import java.util.Scanner;
import java.util.regex.Pattern;


public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Student Mentor Management System ===");

      
        Pattern emailPattern = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

        System.out.println();
        System.out.println("------------------------------------------");
        System.out.println(" Are you a new or existing user?");
        System.out.println("------------------------------------------");
        System.out.println("  [1] New user       - Register an account");
        System.out.println("  [2] Existing user  - Log in");
        System.out.println("------------------------------------------");

        boolean isNewUser;
        while (true) {
            System.out.print("Enter your choice (1/2): ");
            String choice = sc.nextLine().trim().toLowerCase();

            if (choice.equals("1") || choice.equals("new") || choice.equals("n")) {
                isNewUser = true;
                break;
            } else if (choice.equals("2") || choice.equals("existing") || choice.equals("e") || choice.equals("login")) {
                isNewUser = false;
                break;
            } else {
                System.out.println("Invalid choice! Please enter 1 (new user) or 2 (existing user).");
            }
        }

        if (!isNewUser) {
            // === Existing user: go straight to Login, no registration ===
            performLogin(sc, emailPattern);
            sc.close();
            return;
        }

        //  New user: fall through to the existing Register -> Login flow

        //  Role Validation
        String role;
        while (true) {
            System.out.print("Enter your role (student/mentor): ");
            role = sc.nextLine().trim().toLowerCase();

            if (role.equals("student") || role.equals("mentor")) {
                break;
            } else {
                System.out.println(" Invalid role! Please enter either 'student' or 'mentor'.");
            }
        }

        //  Name Validation
        String name;
        while (true) {
            System.out.print("Enter Name: ");
            name = sc.nextLine().trim();

            if (!name.isEmpty()) break;
            else System.out.println(" Name cannot be empty!");
        }

        //  Email Validation
        String email;
        while (true) {
            System.out.print("Enter Email(eg:-user@gmail.com ");
            email = sc.nextLine().trim();

            if (emailPattern.matcher(email).matches()) break;
            else System.out.println("Invalid email format! Example: user@example.com");
        }

        //  Password Validation
        String password;
        while (true) {
            System.out.print("Enter Password (min 4 chars): ");
            password = sc.nextLine();

            if (password.length() >= 4) break;
            else System.out.println("Password must be at least 4 characters long!");
        }

        User user = null;

        try {
            if (role.equals("student")) {
                // === Student Input Validation ===
                String interest;
                while (true) {
                    System.out.print("Enter Interest Area: ");
                    interest = sc.nextLine().trim();
                    if (!interest.isEmpty()) break;
                    else System.out.println("Interest Area cannot be empty!");
                }

                String prefSkill;
                while (true) {
                    System.out.print("Enter Preferred Mentor Skill: ");
                    prefSkill = sc.nextLine().trim();
                    if (!prefSkill.isEmpty()) break;
                    else System.out.println("Preferred Mentor Skill cannot be empty!");
                }

                user = new Student(name, email, password, interest, prefSkill);

            } else if (role.equals("mentor")) {
                // === Mentor Input Validation ===
                String expertise;
                while (true) {
                    System.out.print("Enter Expertise: ");
                    expertise = sc.nextLine().trim();
                    if (!expertise.isEmpty()) break;
                    else System.out.println("Expertise cannot be empty!");
                }

                int maxStudents;
                while (true) {
                    try {
                        System.out.print("Enter Max Students you can mentor: ");
                        maxStudents = Integer.parseInt(sc.nextLine());
                        if (maxStudents > 0) break;
                        else System.out.println("Number of students must be positive!");
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid number!");
                    }
                }

                user = new Mentor(name, email, password, expertise, maxStudents);
            }

            // === Registration ===
            // UserOps.registerUser() hashes+salts the password internally
            // before it ever reaches the database - nothing changes here.
            if (UserOps.registerUser(user)) {
                System.out.println("Registration Successful! Please login to continue.");
            } else {
                System.out.println("Registration Failed. Try again.");
                sc.close();
                return;
            }

            // Force Login (now with retry/exit on failure)
            performLogin(sc, emailPattern);

        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            sc.close();
        }
    }


    private static boolean performLogin(Scanner sc, Pattern emailPattern) {
        while (true) {
            System.out.println("\n=== Login ===");

            //  Email Validation
            String loginEmail;
            while (true) {
                System.out.print("Enter Email: ");
                loginEmail = sc.nextLine().trim();

                if (emailPattern.matcher(loginEmail).matches()) break;
                else System.out.println("Invalid email format! Example: user@example.com");
            }

            //  Password Validation

            String loginPass;
            while (true) {
                System.out.print("Enter Password: ");
                loginPass = sc.nextLine();

                if (!loginPass.isEmpty()) break;
                else System.out.println("Password cannot be empty!");
            }

            if (UserOps.login(loginEmail, loginPass)) {
                System.out.println("Login Successful! You can now access other tasks.");
                return true;
            }

            System.out.println("Login Failed! Incorrect email or password.");

            //  Retry or Exit
            while (true) {
                System.out.print("Would you like to (1) Try again or (2) Exit? Enter 1 or 2: ");
                String retryChoice = sc.nextLine().trim().toLowerCase();

                if (retryChoice.equals("1") || retryChoice.equals("retry") || retryChoice.equals("r")) {
                    break; // breaks this inner menu loop, falls through to the outer while(true) to ask for credentials again
                } else if (retryChoice.equals("2") || retryChoice.equals("exit") || retryChoice.equals("e")) {
                    System.out.println("Exiting. Goodbye!");
                    return false;
                } else {
                    System.out.println("Invalid choice! Please enter 1 or 2.");
                }
            }
            // loop continues here -> back to the top of the outer while(true), asking for credentials again
        }
    }
}