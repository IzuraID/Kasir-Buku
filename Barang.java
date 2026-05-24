public class Barang {
    public String kode, nama;
    public double hargaDasar, hargaJual;
    public int stok;

    public Barang(String kode, String nama, double hargaDasar, double hargaJual, int stok) {
        this.kode = kode; this.nama = nama; this.hargaDasar = hargaDasar; this.hargaJual = hargaJual; this.stok = stok;
    }

    public String toCSV() {
        return kode + "," + nama + "," + hargaDasar + "," + hargaJual + "," + stok;
    }

    public static Barang fromCSV(String csv) {
        String[] p = csv.split(",");
        if(p.length >= 5) {
            return new Barang(p[0], p[1], Double.parseDouble(p[2]), Double.parseDouble(p[3]), Integer.parseInt(p[4]));
        }
        return null;
    }
}
