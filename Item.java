public abstract class Item {
    private int id;
    private String name;
    private String category;
    private String color;
    private String description;
    private String location;
    private String date;
    private String reporterName;
    private String contact;

    public Item(int id, String name, String category, String color,
                String description, String location, String date,
                String reporterName, String contact) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.color = color;
        this.description = description;
        this.location = location;
        this.date = date;
        this.reporterName = reporterName;
        this.contact = contact;
    }

    public abstract String getType();

    public abstract String getLocationLabel();

    public abstract String getDateLabel();

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }
}
