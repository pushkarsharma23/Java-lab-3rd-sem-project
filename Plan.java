public class Plan {
    private int id;
    private String name;
    private int durationMonths;
    private double fee;

    public Plan(int id, String name, int durationMonths, double fee) {
        this.id = id;
        this.name = name;
        this.durationMonths = durationMonths;
        this.fee = fee;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getDurationMonths() { return durationMonths; }
    public double getFee() { return fee; }

   
    @Override
    public String toString() {
        return name + " (Rs." + (int) fee + ", " + durationMonths + " month"
                + (durationMonths > 1 ? "s" : "") + ")";
    }
}
