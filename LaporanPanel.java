import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class LaporanPanel extends JPanel {
    public LaporanPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("Laporan"));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Laporan Stok Barang", "Laporan Kasir"});
        JComboBox<String> cmbWaktu = new JComboBox<>(new String[]{"Harian", "Mingguan", "Bulanan", "Tahunan"});
        JButton btnFilter = new JButton("Tampilkan");
        JButton btnCetak = new JButton("Cetak");

        top.add(new JLabel("Jenis:")); top.add(cmbJenis);
        top.add(new JLabel("Waktu:")); top.add(cmbWaktu);
        top.add(btnFilter);
        top.add(btnCetak);

        JTable table = new JTable();
        
        btnFilter.addActionListener(e -> {
            if(cmbJenis.getSelectedIndex() == 0) {
                String[] cols = {"No", "Nama Barang", "Jumlah Barang", "Harga"};
                DefaultTableModel m = new DefaultTableModel(cols, 0);
                for(int i=0; i<Database.listBarang.size(); i++) {
                    Barang b = Database.listBarang.get(i);
                    m.addRow(new Object[]{i+1, b.nama, b.stok, Utils.formatRupiah(b.hargaJual)});
                }
                table.setModel(m);
            } else {
                String[] cols = {"Nama Barang", "Jumlah", "Harga", "Tanggal"};
                DefaultTableModel m = new DefaultTableModel(cols, 0);
                String filterWaktu = cmbWaktu.getSelectedItem().toString();
                Calendar nCal = Calendar.getInstance();
                
                List<String> trxIds = new ArrayList<>();
                Map<String, Date> trxDates = new HashMap<>();
                
                File ft = new File(Database.FILE_TRANSAKSI);
                if(ft.exists()) {
                    try(BufferedReader br = new BufferedReader(new FileReader(ft))) {
                        String line;
                        while((line = br.readLine()) != null) {
                            Transaksi t = Transaksi.fromCSV(line);
                            if(t != null) {
                                Calendar tCal = Calendar.getInstance();
                                tCal.setTime(t.tanggal);
                                boolean match = false;
                                if(filterWaktu.equals("Harian") && tCal.get(Calendar.DAY_OF_YEAR) == nCal.get(Calendar.DAY_OF_YEAR) && tCal.get(Calendar.YEAR) == nCal.get(Calendar.YEAR)) match = true;
                                else if(filterWaktu.equals("Mingguan") && tCal.get(Calendar.WEEK_OF_YEAR) == nCal.get(Calendar.WEEK_OF_YEAR) && tCal.get(Calendar.YEAR) == nCal.get(Calendar.YEAR)) match = true;
                                else if(filterWaktu.equals("Bulanan") && tCal.get(Calendar.MONTH) == nCal.get(Calendar.MONTH) && tCal.get(Calendar.YEAR) == nCal.get(Calendar.YEAR)) match = true;
                                else if(filterWaktu.equals("Tahunan") && tCal.get(Calendar.YEAR) == nCal.get(Calendar.YEAR)) match = true;
                                
                                if(match) { trxIds.add(t.id); trxDates.put(t.id, t.tanggal); }
                            }
                        }
                    } catch(Exception ex) {}
                }
                
                File fd = new File(Database.FILE_DETAIL_TRANSAKSI);
                if(fd.exists()) {
                    try(BufferedReader br = new BufferedReader(new FileReader(fd))) {
                        String line;
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                        while((line = br.readLine()) != null) {
                            DetailTransaksi dt = DetailTransaksi.fromCSV(line);
                            if(dt != null && trxIds.contains(dt.idTransaksi)) {
                                m.addRow(new Object[]{dt.namaBarang, dt.qty, Utils.formatRupiah(dt.harga), sdf.format(trxDates.get(dt.idTransaksi))});
                            }
                        }
                    } catch(Exception ex) {}
                }
                table.setModel(m);
            }
        });

        btnCetak.addActionListener(e -> {
            try {
                PrintWriter pw = new PrintWriter(new FileWriter("cetak_laporan.txt"));
                pw.println("=== LAPORAN ===");
                pw.println("Jenis: " + cmbJenis.getSelectedItem());
                pw.println("Waktu: " + cmbWaktu.getSelectedItem());
                pw.println("---------------------------------");
                for(int i=0; i<table.getRowCount(); i++) {
                    for(int j=0; j<table.getColumnCount(); j++) {
                        pw.print(table.getColumnName(j) + ": " + table.getValueAt(i, j) + " | ");
                    }
                    pw.println();
                }
                pw.close();
                JOptionPane.showMessageDialog(this, "Laporan dicetak ke cetak_laporan.txt");
            } catch(Exception ex) {}
        });

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }
}
