public class DetailTransaksi {
    public String idTransaksi;
    public String kodeBarang;
    public String namaBarang;
    public int qty;
    public double harga;

    public DetailTransaksi(String idTransaksi, String kodeBarang, String namaBarang, int qty, double harga) {
        this.idTransaksi = idTransaksi; this.kodeBarang = kodeBarang; this.namaBarang = namaBarang; this.qty = qty; this.harga = harga;
    }

    public String toCSV() {
        return idTransaksi + "," + kodeBarang + "," + namaBarang + "," + qty + "," + harga;
    }

    public static DetailTransaksi fromCSV(String csv) {
        String[] p = csv.split(",");
        if(p.length >= 5) {
            return new DetailTransaksi(p[0], p[1], p[2], Integer.parseInt(p[3]), Double.parseDouble(p[4]));
        }
        return null;
    }
}
