import java.util.ArrayList;

public class LostFoundSystem {
    private String[] categories = {
        "Electronics", "Documents", "Accessories", "Books", "Bags", "Others"
    };
    private ArrayList<Item> activeItems;
    private ArrayList<RecoveryRecord> recoveryHistory;
    private int nextId;

    public LostFoundSystem() {
        activeItems = new ArrayList<Item>();
        recoveryHistory = new ArrayList<RecoveryRecord>();
        nextId = 1;
    }

    public int getCategoryCount() {
        return categories.length;
    }

    public String getCategory(int index) {
        return categories[index];
    }

    public Item reportItem(boolean lost, String name, String category, String color,
                           String description, String location, String date,
                           String reporterName, String contact) {
        Item item;
        if (lost) {
            item = new LostItem(nextId, name, category, color, description,
                                location, date, reporterName, contact);
        } else {
            item = new FoundItem(nextId, name, category, color, description,
                                 location, date, reporterName, contact);
        }
        activeItems.add(item);
        nextId++;
        return item;
    }

    public int countActive() {
        return activeItems.size();
    }

    public int countActive(String type) {
        int count = 0;
        for (Item item : activeItems) {
            if (item.getType().equals(type)) {
                count++;
            }
        }
        return count;
    }

    public int countRecovered() {
        return recoveryHistory.size();
    }

    public int countRecovered(String type) {
        int count = 0;
        for (RecoveryRecord record : recoveryHistory) {
            Item item = record.getItem();
            if (item.getType().equals(type)) {
                count++;
            }
        }
        return count;
    }

    public int countActiveInCategory(String category) {
        int count = 0;
        for (Item item : activeItems) {
            if (item.getCategory().equals(category)) {
                count++;
            }
        }
        return count;
    }

    public int countRecoveredInCategory(String category) {
        int count = 0;
        for (RecoveryRecord record : recoveryHistory) {
            Item item = record.getItem();
            if (item.getCategory().equals(category)) {
                count++;
            }
        }
        return count;
    }

    public ArrayList<Item> getActiveItems() {
        ArrayList<Item> results = new ArrayList<Item>();
        for (Item item : activeItems) {
            results.add(item);
        }
        return results;
    }

    public ArrayList<Item> getActiveItems(String type) {
        ArrayList<Item> results = new ArrayList<Item>();
        for (Item item : activeItems) {
            if (item.getType().equals(type)) {
                results.add(item);
            }
        }
        return results;
    }

    public ArrayList<Item> findByCategory(String category) {
        ArrayList<Item> results = new ArrayList<Item>();
        for (Item item : activeItems) {
            if (item.getCategory().equalsIgnoreCase(category)) {
                results.add(item);
            }
        }
        return results;
    }

    public ArrayList<Item> searchText(int field, String keyword) {
        return searchText(field, keyword, false);
    }

    public ArrayList<Item> searchText(int field, String keyword, boolean partial) {
        ArrayList<Item> results = new ArrayList<Item>();
        for (Item item : activeItems) {
            String value = getSearchValue(item, field);
            if (matchesSearchText(value, keyword, partial)) {
                results.add(item);
            }
        }
        return results;
    }

    private boolean matchesSearchText(String value, String keyword, boolean partial) {
        if (!partial) {
            return value.equalsIgnoreCase(keyword);
        }
        int length = keyword.length();
        for (int start = 0; start <= value.length() - length; start++) {
            String part = value.substring(start, start + length);
            if (part.equalsIgnoreCase(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String getSearchValue(Item item, int field) {
        switch (field) {
            case 2:
                return item.getName();
            case 4:
                return item.getColor();
            case 5:
                return item.getLocation();
            default:
                return "";
        }
    }

    private int findActiveIndex(int id) {
        for (int index = 0; index < activeItems.size(); index++) {
            Item item = activeItems.get(index);
            if (item.getId() == id) {
                return index;
            }
        }
        return -1;
    }

    public Item findActiveItem(int id) {
        int index = findActiveIndex(id);
        if (index == -1) {
            return null;
        }
        return activeItems.get(index);
    }

    public RecoveryRecord findRecoveredItem(int id) {
        for (RecoveryRecord record : recoveryHistory) {
            Item item = record.getItem();
            if (item.getId() == id) {
                return record;
            }
        }
        return null;
    }

    public RecoveryRecord recoverItem(int id, String recoveryDate) {
        int index = findActiveIndex(id);
        if (index == -1) {
            return null;
        }
        Item item = activeItems.get(index);
        RecoveryRecord record = new RecoveryRecord(item, recoveryDate);
        recoveryHistory.add(record);
        activeItems.remove(index);
        return record;
    }

    public ArrayList<RecoveryRecord> getRecoveryHistory() {
        ArrayList<RecoveryRecord> results = new ArrayList<RecoveryRecord>();
        for (RecoveryRecord record : recoveryHistory) {
            results.add(record);
        }
        return results;
    }

    public ArrayList<Item> findMatchesFor(Item lost) {
        ArrayList<Item> results = new ArrayList<Item>();
        for (Item found : activeItems) {
            if (found.getType().equals("Found") && isPossibleMatch(lost, found)) {
                results.add(found);
            }
        }
        return results;
    }

    private boolean isPossibleMatch(Item lost, Item found) {
        boolean[] shared = compareMatchFields(lost, found);
        boolean sameName = shared[0];
        boolean supportingMatch = shared[1] || shared[2] || shared[3];
        return sameName && supportingMatch;
    }

    public boolean[] compareMatchFields(Item lost, Item found) {
        boolean[] shared = new boolean[4];
        shared[0] = lost.getName().equalsIgnoreCase(found.getName());
        shared[1] = lost.getCategory().equalsIgnoreCase(found.getCategory());
        shared[2] = lost.getColor().equalsIgnoreCase(found.getColor());
        shared[3] = lost.getLocation().equalsIgnoreCase(found.getLocation());
        return shared;
    }
}
