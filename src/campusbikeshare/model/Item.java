package campusbikeshare.model;


public class Item {
  
    public static final double MAX_RATE = 999.99;

    private int id;               
    private String tag;
    private String model;
    private double hourlyRate;
    private boolean available;

   
    public Item(String tag, String model, double hourlyRate, boolean available) {
        this(0, tag, model, hourlyRate, available);
    }

   
    public Item(int id, String tag, String model, double hourlyRate, boolean available) {
        this.id = id;
        this.tag = checkText(tag, "Tag");
        this.model = checkText(model, "Model");
        this.hourlyRate = checkRate(hourlyRate);
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = checkText(tag, "Tag");
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = checkText(model, "Model");
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = checkRate(hourlyRate);
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

   
    private static String checkText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }

    private static double checkRate(double rate) {
        if (rate < 0 || rate > MAX_RATE) {
            throw new IllegalArgumentException("Hourly rate must be between 0 and " + MAX_RATE + ".");
        }
        return rate;
    }

    @Override
    public String toString() {
        return String.format("Bike{id=%d, tag='%s', model='%s', rate=$%.2f/hr, status=%s}",
                id, tag, model, hourlyRate, available ? "available" : "in use");
    }
}
