import java.text.NumberFormat;
import java.util.Locale;

public class Utils {
    public static final Locale idrLocale = new Locale("id", "ID");

    public static String formatRupiah(double nominal) {
        NumberFormat format = NumberFormat.getCurrencyInstance(idrLocale);
        return format.format(nominal);
    }

    public static double parseRupiah(String text) {
        try {
            NumberFormat format = NumberFormat.getCurrencyInstance(idrLocale);
            return format.parse(text).doubleValue();
        } catch(Exception e) {
            String plain = text.replaceAll("[^\\d.]", "");
            try { return Double.parseDouble(plain); } catch(Exception ex) { return 0; }
        }
    }
}
