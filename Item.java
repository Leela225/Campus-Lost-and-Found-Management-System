import java.time.LocalDate;
import java.util.Base64;

/**
 * Data model for one lost or found item.
 * Text fields are Base64 encoded in the file so commas and special characters
 * do not break the pipe-delimited record format.
 */
public class Item {
    private final String itemId;
    private final String itemName;
    private final String category;
    private final String description;
    private final String location;
    private final String contact;
    private final String type;
    private final String status;
    private final String date;

    public Item(String itemId, String itemName, String category, String description,
                String location, String contact, String type, String status, String date) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.category = category;
        this.description = description;
        this.location = location;
        this.contact = contact;
        this.type = type;
        this.status = status;
        this.date = date;
    }

    public String getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getContact() { return contact; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public String getDate() { return date; }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), java.nio.charset.StandardCharsets.UTF_8);
    }

    public String toFileLine() {
        return String.join("|", itemId, encode(itemName), encode(category), encode(description),
                encode(location), encode(contact), type, status, date);
    }

    public static Item fromFileLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length != 9) throw new IllegalArgumentException("Invalid item record");
        return new Item(p[0], decode(p[1]), decode(p[2]), decode(p[3]), decode(p[4]),
                decode(p[5]), p[6], p[7], p[8]);
    }
}
