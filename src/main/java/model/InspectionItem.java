package model;

import java.io.Serializable;

/** Mot hang muc trong phieu "Suc khoe xe" (checklist da diem): Tot / Can luu y / Can thay ngay. */
public class InspectionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Danh sach hang muc kiem tra mac dinh cho moi phieu. */
    public static final String[] DEFAULT_ITEMS = {
        "Lốp xe & áp suất lốp",
        "Hệ thống phanh (má, đĩa, dầu phanh)",
        "Đèn chiếu sáng & xi nhan",
        "Ắc quy & hệ thống sạc",
        "Dầu động cơ",
        "Nước làm mát",
        "Hệ thống treo & giảm xóc",
        "Gạt mưa & nước rửa kính",
        "Điều hòa & lọc gió cabin"
    };

    private int id;
    private int repairOrderId;
    private String itemName;
    private String status; // GOOD, WARNING, CRITICAL
    private String note;

    public InspectionItem() {
    }

    public InspectionItem(int id, int repairOrderId, String itemName, String status, String note) {
        this.id = id;
        this.repairOrderId = repairOrderId;
        this.itemName = itemName;
        this.status = status;
        this.note = note;
    }

    public InspectionItem(String itemName, String status, String note) {
        this.itemName = itemName;
        this.status = status;
        this.note = note;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRepairOrderId() { return repairOrderId; }
    public void setRepairOrderId(int repairOrderId) { this.repairOrderId = repairOrderId; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getStatusLabel() {
        if ("CRITICAL".equals(status)) {
            return "Cần thay ngay";
        }
        if ("WARNING".equals(status)) {
            return "Cần lưu ý";
        }
        return "Tốt";
    }

    @Override
    public String toString() {
        return "InspectionItem [id=" + id + ", repairOrderId=" + repairOrderId + ", itemName=" + itemName
                + ", status=" + status + ", note=" + note + "]";
    }
}
