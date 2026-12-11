import java.util.Scanner;

public class InputHelper {
    private Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            if (hasControlCharacter(line)) {
                System.out.println("Error: enter plain text without tabs or control characters.");
            } else {
                String text = line.trim();
                if (!text.equals("")) {
                    return text;
                }
                System.out.println("Error: this field is required.");
            }
        }
    }

    private boolean hasControlCharacter(String text) {
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character < ' ' || (character >= 127 && character <= 159)) {
                return true;
            }
        }
        return false;
    }

    public String readDate(String label) {
        while (true) {
            String date = readText(label + " (YYYY-MM-DD): ");
            if (hasDateFormat(date) && isCalendarDate(date)) {
                return date;
            }
            System.out.println("Error: enter a valid calendar date in YYYY-MM-DD format.");
        }
    }

    private boolean hasDateFormat(String date) {
        if (date.length() != 10) {
            return false;
        }
        for (int index = 0; index < date.length(); index++) {
            char character = date.charAt(index);
            if (index == 4 || index == 7) {
                if (character != '-') {
                    return false;
                }
            } else if (character < '0' || character > '9') {
                return false;
            }
        }
        return true;
    }

    private boolean isCalendarDate(String date) {
        int year = Integer.parseInt(date.substring(0, 4));
        int month = Integer.parseInt(date.substring(5, 7));
        int day = Integer.parseInt(date.substring(8, 10));
        if (year < 1 || month < 1 || month > 12 || day < 1) {
            return false;
        }
        return day <= daysInMonth(year, month);
    }

    private int daysInMonth(int year, int month) {
        switch (month) {
            case 2:
                if (isLeapYear(year)) {
                    return 29;
                }
                return 28;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            default:
                return 31;
        }
    }

    private boolean isLeapYear(int year) {
        if (year % 400 == 0) {
            return true;
        }
        if (year % 100 == 0) {
            return false;
        }
        return year % 4 == 0;
    }

    private int readNumber(String prompt) {
        while (true) {
            String text = readText(prompt);
            try {
                int number = Integer.parseInt(text);
                return number;
            } catch (NumberFormatException exception) {
                System.out.println("Error: enter a whole number in the supported range.");
            }
        }
    }

    public int readChoice(String prompt, int min, int max) {
        while (true) {
            int choice = readNumber(prompt);
            if (choice >= min && choice <= max) {
                return choice;
            }
            System.out.println("Error: choose a number from " + min + " to " + max + ".");
        }
    }

    public int readIdOrBack(String prompt) {
        while (true) {
            int id = readNumber(prompt);
            if (id >= 0) {
                return id;
            }
            System.out.println("Error: enter a positive item ID or 0 to go back.");
        }
    }

    public boolean confirm(String prompt) {
        while (true) {
            String answer = readText(prompt + " (Y/N): ");
            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("N")) {
                return false;
            }
            System.out.println("Error: enter Y or N.");
        }
    }

    public void pause() {
        System.out.print("\nPress Enter to return to the homepage...");
        scanner.nextLine();
    }
}
