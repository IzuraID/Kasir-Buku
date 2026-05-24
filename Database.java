import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Database {
    public static List<User> listUser = new ArrayList<>();
    public static List<Barang> listBarang = new ArrayList<>();
    public static User currentUser = null;

    public static final String FILE_BARANG = "stok_barang.txt";
    public static final String FILE_TRANSAKSI = "transaksi.txt";
    public static final String FILE_DETAIL_TRANSAKSI = "detail_transaksi.txt";
    public static final String FILE_LOGIN = "login_log.txt";

    public static void initDummyData() {
        listUser.add(new User("admin", "admin", "admin"));
        listUser.add(new User("kasir", "kasir", "kasir"));
        listUser.add(new User("manajer", "manajer", "manajer"));
    }

    public static void loadStok() {
        listBarang.clear();
        File f = new File(FILE_BARANG);
        if(!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while((line = br.readLine()) != null) {
                Barang b = Barang.fromCSV(line);
                if(b != null) listBarang.add(b);
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    public static void simpanStok() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_BARANG))) {
            for(Barang b : listBarang) {
                pw.println(b.toCSV());
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public static void catatLogin(User u) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_LOGIN, true))) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            pw.println(sdf.format(new Date()) + "," + u.username + "," + u.status);
        } catch(Exception e) { e.printStackTrace(); }
    }
}
