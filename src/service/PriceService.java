package service;

import model.ServicePrice;
import java.util.List;

// manage service price
public class PriceService {

    private static final String FILE = "service_prices.txt";

    // read current service price
    // default normal 80, major 250
    public static ServicePrice load() {
        List<String> lines = FileManager.readAllLines(FILE);
        if (lines.isEmpty()) {
            ServicePrice defaults = new ServicePrice(80.00, 250.00);
            save(defaults);
            return defaults;
        }
        return ServicePrice.fromFileString(lines.get(0));
    }

    // save the current price to file by overwriting the whole file
    public static void save(ServicePrice p) {
        FileManager.writeAllLines(FILE, List.of(p.toFileString()));
    }
}