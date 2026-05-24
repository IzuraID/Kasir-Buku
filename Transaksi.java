import java.text.SimpleDateFormat;
import java.util.Date;

public class Transaksi {
    public String id;
    public Date tanggal;
    public double total;

    public Transaksi(String id, Date tanggal, double total) {
        this.id = id; this.tanggal = tanggal; this.total = total;
    }

    public String toCSV() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return id + "," + sdf.format(tanggal) + "," + total;
    }

    public static Transaksi fromCSV(String csv) {
        try {
            String[] p = csv.split(",");
            if(p.length >= 3) {
                return new Transaksi(p[0], new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(p[1]), Double.parseDouble(p[2]));
            }
        } catch(Exception e){}
        return null;
    }
}
