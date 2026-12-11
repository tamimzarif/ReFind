import java.util.ArrayList;

public class Menu {
    private LostFoundSystem system;
    private InputHelper input;
    private Display display;

    public Menu(LostFoundSystem system, InputHelper input) {
        this.system = system;
        this.input = input;
        display = new Display();
    }

    public void run() {
        boolean running = true;
        while (running) {
            display.showHome(system);
            int choice = input.readChoice("Choose an option: ", 0, 10);
            if (choice == 0) {
                if (confirmExit()) {
                    running = false;
                }
            } else {
                runOperation(choice);
            }
        }
    }

    private void runOperation(int choice) {
        switch (choice) {
            case 1:
                reportItem(true);
                break;
            case 2:
                reportItem(false);
                break;
            case 3:
                browseItems();
                return;
            case 4:
                searchItems();
                return;
            case 5:
                showMatches();
                break;
            case 6:
                editItem();
                return;
            case 7:
                recoverItem();
                break;
            case 8:
                display.showCredits();
                break;
            case 9:
                display.showHistory(system);
                break;
            case 10:
                display.showStatistics(system);
                break;
        }
        input.pause();
    }

    private boolean confirmExit() {
        display.heading("EXIT SYSTEM");
        System.out.println("All active reports and recovery history will be lost when you exit.");
        if (input.confirm("Exit ReFind now?")) {
            System.out.println("Thank you for using ReFind. Goodbye!");
            return true;
        }
        System.out.println("Exit canceled. Returning to the homepage.");
        return false;
    }

    private void reportItem(boolean lost) {
        String locationPrompt;
        String dateLabel;
        if (lost) {
            display.heading("REPORT LOST ITEM");
            locationPrompt = "Last seen at: ";
            dateLabel = "Date lost";
        } else {
            display.heading("REPORT FOUND ITEM");
            locationPrompt = "Found at: ";
            dateLabel = "Date found";
        }

        String category = chooseCategory();
        if (category == null) {
            System.out.println("Report canceled.");
            return;
        }

        String name = input.readText("Item name: ");
        String color = input.readText("Color: ");
        String description = input.readText("Description: ");
        String location = input.readText(locationPrompt);
        String date = input.readDate(dateLabel);
        String reporterName = input.readText("Reporter name: ");
        String contact = input.readText("Contact (phone or email): ");

        display.showReportReview(lost, name, category, color, description,
                                 location, date, reporterName, contact);
        if (!input.confirm("Save this report?")) {
            System.out.println("Report canceled. No item was added.");
            return;
        }

        Item item = system.reportItem(lost, name, category, color, description,
                                      location, date, reporterName, contact);
        System.out.println("Success: report saved as item #" + item.getId() + ".");
        display.showItem(item);
    }

    private String chooseCategory() {
        display.heading("SELECT CATEGORY");
        display.showCategories(system);
        int choice = input.readChoice("Category number: ", 0, system.getCategoryCount());
        if (choice == 0) {
            return null;
        }
        return system.getCategory(choice - 1);
    }

    private void browseItems() {
        if (!hasActiveItems()) {
            return;
        }
        while (true) {
            display.showBrowseMenu(system);
            int choice = input.readChoice("Browse option: ", 0, 4);
            if (choice == 0) {
                return;
            }
            showBrowseResult(choice);
        }
    }

    private void showBrowseResult(int choice) {
        switch (choice) {
            case 1:
                display.showItems("ALL ACTIVE ITEMS", system.getActiveItems());
                break;
            case 2:
                display.showItems("ACTIVE LOST ITEMS", system.getActiveItems("Lost"));
                break;
            case 3:
                display.showItems("ACTIVE FOUND ITEMS", system.getActiveItems("Found"));
                break;
            case 4:
                String category = chooseCategory();
                if (category != null) {
                    display.showItems("CATEGORY: " + category, system.findByCategory(category));
                }
                break;
        }
    }

    private void searchItems() {
        if (system.countRecovered() == 0 && !hasActiveItems()) {
            return;
        }
        while (true) {
            display.showSearchMenu();
            int choice = input.readChoice("Search option: ", 0, 5);
            if (choice == 0) {
                return;
            }
            showSearchResult(choice);
        }
    }

    private void showSearchResult(int field) {
        if (field == 1) {
            Item item = askForActiveItem();
            if (item != null) {
                display.heading("SEARCH RESULT BY ID");
                display.showItem(item);
            }
            return;
        }

        if (field == 3) {
            String category = chooseCategory();
            if (category != null) {
                display.showItems("SEARCH RESULTS: " + category, system.findByCategory(category));
            }
            return;
        }

        String label = getSearchLabel(field);
        String keyword = input.readText(label + ": ");
        ArrayList<Item> results = system.searchText(field, keyword);
        boolean partial = false;
        if (results.size() == 0) {
            results = system.searchText(field, keyword, true);
            partial = results.size() > 0;
        }
        display.showSearchResults(label, keyword, results, partial);
    }

    private String getSearchLabel(int field) {
        switch (field) {
            case 2:
                return "Name";
            case 4:
                return "Color";
            default:
                return "Location";
        }
    }

    private void showMatches() {
        display.heading("FIND POSSIBLE MATCHES");
        int lostCount = system.countActive("Lost");
        int foundCount = system.countActive("Found");
        if (lostCount == 0 || foundCount == 0) {
            System.out.println("At least one active lost report and one active found report are needed.");
            return;
        }

        System.out.println("A pair needs the same name and at least one shared category, color, or location.");
        System.out.println("Comparisons ignore letter case.");
        ArrayList<Item> lostItems = system.getActiveItems("Lost");
        int pairCount = 0;
        for (Item lost : lostItems) {
            ArrayList<Item> matches = system.findMatchesFor(lost);
            for (Item found : matches) {
                boolean[] shared = system.compareMatchFields(lost, found);
                display.showMatch(lost, found, shared);
                pairCount++;
            }
        }

        if (pairCount == 0) {
            System.out.println("No possible matches found.");
        } else {
            System.out.println("Possible pairs: " + pairCount + ". Review the reports to verify ownership.");
        }
    }

    private boolean hasActiveItems() {
        if (system.countActive() == 0) {
            display.heading("ACTIVE ITEMS");
            System.out.println("There are no active reports. Use option 1 or 2 to report an item.");
            return false;
        }
        return true;
    }

    private Item askForActiveItem() {
        int id = input.readIdOrBack("Active item ID (0 to go back): ");
        if (id == 0) {
            return null;
        }
        Item item = system.findActiveItem(id);
        if (item != null) {
            return item;
        }
        RecoveryRecord record = system.findRecoveredItem(id);
        if (record == null) {
            System.out.println("Error: active item #" + id + " was not found.");
        } else {
            display.showRecoveredLookup(id, record.getRecoveryDate());
        }
        return null;
    }

    private void editItem() {
        if (!hasActiveItems()) {
            return;
        }
        display.heading("EDIT ITEM INFORMATION");
        Item item = askForActiveItem();
        if (item == null) {
            return;
        }

        while (true) {
            display.showEditMenu(item);
            int field = input.readChoice("Field to edit: ", 0, 8);
            if (field == 0) {
                return;
            }
            editField(item, field);
        }
    }

    private void editField(Item item, int field) {
        String value = readEditValue(item, field);
        if (value == null) {
            System.out.println("Change canceled.");
            return;
        }
        String oldValue = getEditValue(item, field);
        if (oldValue.equals(value)) {
            System.out.println("The value is already saved.");
            return;
        }

        String label = getEditLabel(item, field);
        display.showEditReview(label, oldValue, value);
        if (input.confirm("Save this change?")) {
            applyEdit(item, field, value);
            System.out.println("Success: item #" + item.getId() + " was updated.");
        } else {
            System.out.println("Change canceled.");
        }
    }

    private String readEditValue(Item item, int field) {
        if (field == 2) {
            return chooseCategory();
        }
        String label = getEditLabel(item, field);
        if (field == 6) {
            return input.readDate("New " + label);
        }
        return input.readText("New " + label + ": ");
    }

    private String getEditLabel(Item item, int field) {
        switch (field) {
            case 1:
                return "name";
            case 2:
                return "category";
            case 3:
                return "color";
            case 4:
                return "description";
            case 5:
                return "location (" + item.getLocationLabel() + ")";
            case 6:
                return "date (" + item.getDateLabel() + ")";
            case 7:
                return "reporter name";
            default:
                return "contact";
        }
    }

    private String getEditValue(Item item, int field) {
        switch (field) {
            case 1:
                return item.getName();
            case 2:
                return item.getCategory();
            case 3:
                return item.getColor();
            case 4:
                return item.getDescription();
            case 5:
                return item.getLocation();
            case 6:
                return item.getDate();
            case 7:
                return item.getReporterName();
            default:
                return item.getContact();
        }
    }

    private void applyEdit(Item item, int field, String value) {
        switch (field) {
            case 1:
                item.setName(value);
                break;
            case 2:
                item.setCategory(value);
                break;
            case 3:
                item.setColor(value);
                break;
            case 4:
                item.setDescription(value);
                break;
            case 5:
                item.setLocation(value);
                break;
            case 6:
                item.setDate(value);
                break;
            case 7:
                item.setReporterName(value);
                break;
            case 8:
                item.setContact(value);
                break;
        }
    }

    private void recoverItem() {
        if (!hasActiveItems()) {
            return;
        }
        display.heading("RECOVER / REMOVE ITEM");
        Item item = askForActiveItem();
        if (item == null) {
            return;
        }

        display.showItem(item);
        System.out.println("This report will move from active items to recovery history.");
        if (!input.confirm("Mark item #" + item.getId() + " as recovered?")) {
            System.out.println("Recovery canceled. The item is still active.");
            return;
        }

        String date = readRecoveryDate(item);
        RecoveryRecord record = system.recoverItem(item.getId(), date);
        System.out.println("Success: item #" + item.getId() + " moved to recovery history.");
        display.showItem(record);
    }

    private String readRecoveryDate(Item item) {
        while (true) {
            String date = input.readDate("Recovery date");
            if (date.compareTo(item.getDate()) >= 0) {
                return date;
            }
            System.out.println("Error: the recovery date cannot be before the item date ("
                               + item.getDate() + ").");
        }
    }
}
