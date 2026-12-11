public class RecoveryRecord {
    private Item item;
    private String recoveryDate;

    public RecoveryRecord(Item item, String recoveryDate) {
        this.item = item;
        this.recoveryDate = recoveryDate;
    }

    public Item getItem() {
        return item;
    }

    public String getRecoveryDate() {
        return recoveryDate;
    }
}
