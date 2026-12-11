public class LostItem extends Item {
    public LostItem(int id, String name, String category, String color,
                    String description, String location, String date,
                    String reporterName, String contact) {
        super(id, name, category, color, description, location, date, reporterName, contact);
    }

    @Override
    public String getType() {
        return "Lost";
    }

    @Override
    public String getLocationLabel() {
        return "Last seen at";
    }

    @Override
    public String getDateLabel() {
        return "Date lost";
    }
}
