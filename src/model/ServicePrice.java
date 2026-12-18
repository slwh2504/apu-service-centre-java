package model;


// this hold the price of service types
// default normal 80, major 250
public class ServicePrice {

    private double normalPrice;
    private double majorPrice;

    // durations is fixed
    public static final int NORMAL_DURATION_HOURS = 1;
    public static final int MAJOR_DURATION_HOURS  = 3;

    // load from txt file
    public ServicePrice(double normalPrice, double majorPrice) {
        this.normalPrice = normalPrice;
        this.majorPrice = majorPrice;
    }

    public double getNormalPrice() { return normalPrice; }
    public double getMajorPrice()  { return majorPrice; }

    // prevent manager from saving a negative price by accident
    public void setNormalPrice(double normalPrice) {
        if (normalPrice >= 0) this.normalPrice = normalPrice;
    }
    public void setMajorPrice(double majorPrice) {
        if (majorPrice >= 0) this.majorPrice = majorPrice;
    }

    // return the correct amount based on string service type
    public double getPriceFor(String serviceType) {
        return Appointment.SERVICE_MAJOR.equals(serviceType) ? majorPrice : normalPrice;
    }

    // format the price with 2 decimal before saving to the txt file
    public String toFileString() {
        return String.format("%.2f|%.2f", normalPrice, majorPrice);
    }

    // if the file breaks or is empty then gives a default 80 and 250
    public static ServicePrice fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 2) return new ServicePrice(80.0, 250.0);
        return new ServicePrice(Double.parseDouble(p[0]), Double.parseDouble(p[1]));
    }
}