public class FoundItem extends Item {
    public FoundItem(int id, String name, String category, String color,
                     String description, String location, String date,
                     String reporterName, String contact) {
        super(id, name, category, color, description, location, date, reporterName, contact);
    }

    @Override
    public String getType() {
        return "Found";
    }

    @Override
    public String getLocationLabel() {
        return "Found at";
    }

    @Override
    public String getDateLabel() {
        return "Date found";
    }
}
