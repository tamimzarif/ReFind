import java.util.ArrayList;

public class Display {
    private int panelWidth = 64;
    private int labelWidth = 16;

    public void showHome(LostFoundSystem system) {
        heading("ReFind - Lost & Found Management System");
        showDashboard(system);
        System.out.println("  [1]  Report Lost Item");
        System.out.println("  [2]  Report Found Item");
        System.out.println("  [3]  Browse Items");
        System.out.println("  [4]  Search Items");
        System.out.println("  [5]  Find Possible Matches");
        System.out.println("  [6]  Edit Item Information");
        System.out.println("  [7]  Recover / Remove Item");
        System.out.println("  [8]  Developer Credits");
        System.out.println("  [9]  Recovery History");
        System.out.println("  [10] System Statistics");
        System.out.println("  [0]  Exit System");
        rule();
    }

    private void showDashboard(LostFoundSystem system) {
        int lost = system.countActive("Lost");
        int found = system.countActive("Found");
        int recovered = system.countRecovered();
        int active = system.countActive();
        panelLine("Active: " + active + "   Lost: " + lost + "   Found: " + found
                  + "   Recovered: " + recovered);
        rule();
    }

    public void heading(String title) {
        System.out.println();
        rule();
        panelLine(title);
        rule();
    }

    private void rule() {
        System.out.print("+");
        for (int column = 0; column < panelWidth + 2; column++) {
            System.out.print("-");
        }
        System.out.println("+");
    }

    private void panelLine(String text) {
        System.out.println("| " + padRight(text, panelWidth) + " |");
    }

    private String padRight(String text, int width) {
        String padded = text;
        for (int column = text.length(); column < width; column++) {
            padded = padded + " ";
        }
        return padded;
    }

    public void showBrowseMenu(LostFoundSystem system) {
        heading("BROWSE ACTIVE ITEMS");
        int active = system.countActive();
        int lost = system.countActive("Lost");
        int found = system.countActive("Found");
        System.out.println("  [1] All items   (" + active + ")");
        System.out.println("  [2] Lost items  (" + lost + ")");
        System.out.println("  [3] Found items (" + found + ")");
        System.out.println("  [4] By category");
        System.out.println("  [0] Back to homepage");
        rule();
    }

    public void showSearchMenu() {
        heading("SEARCH ACTIVE ITEMS");
        System.out.println("  [1] By ID");
        System.out.println("  [2] By name");
        System.out.println("  [3] By category");
        System.out.println("  [4] By color");
        System.out.println("  [5] By location");
        System.out.println("  [0] Back to homepage");
        rule();
        System.out.println("Text searches ignore letter case. Exact matches are shown first.");
    }

    public void showCategories(LostFoundSystem system) {
        int count = system.getCategoryCount();
        for (int index = 0; index < count; index++) {
            int number = index + 1;
            String category = system.getCategory(index);
            System.out.println("  [" + number + "] " + category);
        }
        System.out.println("  [0] Back");
        rule();
    }

    public void showEditMenu(Item item) {
        heading("EDIT ITEM #" + item.getId());
        showItem(item);
        System.out.println("  [1] Name");
        System.out.println("  [2] Category");
        System.out.println("  [3] Color");
        System.out.println("  [4] Description");
        System.out.println("  [5] Location");
        System.out.println("  [6] Date");
        System.out.println("  [7] Reporter name");
        System.out.println("  [8] Contact");
        System.out.println("  [0] Back to homepage");
        rule();
    }

    public void showItems(String title, ArrayList<Item> items) {
        heading(title);
        if (items.size() == 0) {
            System.out.println("No active items found for this selection.");
            return;
        }
        System.out.println("Items shown: " + items.size());
        for (Item item : items) {
            showItem(item);
        }
    }

    public void showSearchResults(String label, String keyword, ArrayList<Item> results,
                                  boolean partial) {
        heading("SEARCH RESULTS BY " + label);
        field("Search value", keyword);
        if (partial) {
            field("Match mode", "Partial results (no exact matches)");
        } else {
            field("Match mode", "Exact");
        }
        field("Items shown", "" + results.size());
        if (results.size() > 0) {
            showSearchBreakdown(results);
        }
        rule();

        if (results.size() == 0) {
            System.out.println("No active items match the search value.");
            return;
        }
        for (Item item : results) {
            showItem(item);
        }
    }

    private void showSearchBreakdown(ArrayList<Item> results) {
        int lost = 0;
        int found = 0;
        for (Item item : results) {
            if (item.getType().equals("Lost")) {
                lost++;
            } else {
                found++;
            }
        }
        field("Result types", "Lost: " + lost + "   Found: " + found);
    }

    public void showReportReview(boolean lost, String name, String category, String color,
                                 String description, String location, String date,
                                 String reporterName, String contact) {
        if (lost) {
            heading("REVIEW LOST REPORT");
        } else {
            heading("REVIEW FOUND REPORT");
        }
        field("Name", name);
        field("Category", category);
        field("Color", color);
        field("Description", description);
        if (lost) {
            field("Last seen at", location);
            field("Date lost", date);
        } else {
            field("Found at", location);
            field("Date found", date);
        }
        field("Reporter", reporterName);
        field("Contact", contact);
        rule();
    }

    public void showEditReview(String label, String oldValue, String newValue) {
        heading("REVIEW CHANGE: " + label);
        field("Current value", oldValue);
        field("New value", newValue);
        rule();
    }

    public void showItem(Item item) {
        rule();
        panelLine("ITEM #" + item.getId() + "  |  " + item.getType());
        rule();
        showItemDetails(item);
        rule();
    }

    public void showItem(RecoveryRecord record) {
        Item item = record.getItem();
        rule();
        panelLine("ITEM #" + item.getId() + "  |  Recovered  |  Originally " + item.getType());
        rule();
        field("Recovered on", record.getRecoveryDate());
        showItemDetails(item);
        rule();
    }

    private void showItemDetails(Item item) {
        field("Name", item.getName());
        field("Category", item.getCategory());
        field("Color", item.getColor());
        field("Description", item.getDescription());
        field(item.getLocationLabel(), item.getLocation());
        field(item.getDateLabel(), item.getDate());
        field("Reporter", item.getReporterName());
        field("Contact", item.getContact());
    }

    private void field(String label, String value) {
        String prefix = padRight(label, labelWidth) + ": ";
        int valueWidth = panelWidth - prefix.length();
        int start = 0;

        while (start < value.length()) {
            int end = findLineEnd(value, start, valueWidth);
            String part = value.substring(start, end);
            panelLine(prefix + part);
            start = skipSpaces(value, end);
            prefix = padRight("", labelWidth + 2);
        }
    }

    private int findLineEnd(String value, int start, int width) {
        int limit = start + width;
        if (limit >= value.length()) {
            return value.length();
        }
        for (int index = limit; index > start; index--) {
            if (value.charAt(index) == ' ') {
                return index;
            }
        }
        return limit;
    }

    private int skipSpaces(String value, int start) {
        int next = start;
        while (next < value.length() && value.charAt(next) == ' ') {
            next++;
        }
        return next;
    }

    public void showMatch(Item lost, Item found, boolean[] shared) {
        heading("POSSIBLE MATCH: LOST #" + lost.getId() + " / FOUND #" + found.getId());
        showMatchEvidence(shared);
        showItem(lost);
        showItem(found);
    }

    private void showMatchEvidence(boolean[] shared) {
        String[] fields = {"Name", "Category", "Color", "Location"};
        panelLine(padRight("Compared field", 20) + "Result");
        rule();
        for (int index = 0; index < fields.length; index++) {
            String result = "Different";
            if (shared[index]) {
                result = "Same";
            }
            panelLine(padRight(fields[index], 20) + result);
        }
        rule();
    }

    public void showHistory(LostFoundSystem system) {
        heading("RECOVERY HISTORY");
        ArrayList<RecoveryRecord> history = system.getRecoveryHistory();
        if (history.size() == 0) {
            System.out.println("No items have been recovered this session.");
            return;
        }
        field("Recovered total", "" + history.size());
        field("Originally lost", "" + system.countRecovered("Lost"));
        field("Originally found", "" + system.countRecovered("Found"));
        rule();
        System.out.println("Latest recovery shown first.");
        for (int index = history.size() - 1; index >= 0; index--) {
            RecoveryRecord record = history.get(index);
            showItem(record);
        }
    }

    public void showStatistics(LostFoundSystem system) {
        heading("SYSTEM STATISTICS");
        statisticsRow("REPORT TYPE", "ACTIVE", "RECOVERED", "TOTAL");
        rule();
        showTypeTotals(system, "Lost");
        showTypeTotals(system, "Found");
        rule();
        int active = system.countActive();
        int recovered = system.countRecovered();
        statisticsRow("All reports", "" + active, "" + recovered, "" + (active + recovered));
        rule();
        showCategoryTotals(system);
    }

    private void showTypeTotals(LostFoundSystem system, String type) {
        int active = system.countActive(type);
        int recovered = system.countRecovered(type);
        int total = active + recovered;
        statisticsRow(type, "" + active, "" + recovered, "" + total);
    }

    private void statisticsRow(String type, String active, String recovered, String total) {
        String row = padRight(type, 20) + padRight(active, 14)
                   + padRight(recovered, 16) + total;
        panelLine(row);
    }

    private void showCategoryTotals(LostFoundSystem system) {
        heading("ITEMS BY CATEGORY");
        statisticsRow("CATEGORY", "ACTIVE", "RECOVERED", "TOTAL");
        rule();
        for (int index = 0; index < system.getCategoryCount(); index++) {
            String category = system.getCategory(index);
            int active = system.countActiveInCategory(category);
            int recovered = system.countRecoveredInCategory(category);
            int total = active + recovered;
            statisticsRow(category, "" + active, "" + recovered, "" + total);
        }
        rule();
    }

    public void showRecoveredLookup(int id, String recoveryDate) {
        heading("ITEM ALREADY RECOVERED");
        field("Item ID", "#" + id);
        field("Recovered on", recoveryDate);
        rule();
        System.out.println("Open option 9 to see the full recovery record.");
    }

    public void showCredits() {
        heading("DEVELOPER CREDITS");
        panelLine("252-15-816 | Zarif Tahmid Tamim");
        panelLine("252-15-833 | Yousha Ahmad");
        panelLine("252-15-841 | Md. Ahsan Kadir Emon");
        panelLine("252-15-842 | Prottasha Bormon");
        panelLine("252-15-844 | Sabiqun Nahar Tiza");
        panelLine("");
        panelLine("Department of Computer Science & Engineering");
        panelLine("Daffodil International University");
        rule();
    }
}
