import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class KasirPanel extends JPanel {
    private DefaultTableModel modelKasir;
    private JLabel lblTotalKasir, lblKembaliKasir;
    private JTextField txtBayarKasir;
    private double totalBelanjaKasir = 0;

    public KasirPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header
        JPanel header = new JPanel(new GridLayout(5, 1));
        header.add(new JLabel("TOKO KASIR GRAMEDIA", SwingConstants.CENTER));
        header.add(new JLabel("Alamat: Jl. Sudirman No. 123 | Telp: 0812-3456-7890 | Email: cs@gramedia.com", SwingConstants.CENTER));
        
        JLabel lblWaktu = new JLabel("", SwingConstants.CENTER);
        header.add(lblWaktu);
        new javax.swing.Timer(1000, e -> lblWaktu.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()))).start();
        
        JPanel inputKasir = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtInput = new JTextField(15);
        JTextField txtQty = new JTextField(5);
        JButton btnNambah = new JButton("Nambah");
        inputKasir.add(new JLabel("Kode/Nama Barang:")); inputKasir.add(txtInput);
        inputKasir.add(new JLabel("Jumlah:")); inputKasir.add(txtQty);
        inputKasir.add(btnNambah);
        header.add(inputKasir);

        // Table
        String[] cols = {"No", "Banyaknya", "Nama Barang", "Harga@", "Jumlah"};
        modelKasir = new DefaultTableModel(cols, 0);
        JTable table = new JTable(modelKasir);
        
        // Bottom Panel
        JPanel bottom = new JPanel(new BorderLayout());
        
        JPanel totals = new JPanel(new GridLayout(3, 2, 5, 5));
        lblTotalKasir = new JLabel("Rp 0");
        txtBayarKasir = new JTextField();
        lblKembaliKasir = new JLabel("Rp 0");
        
        totals.add(new JLabel("Jumlah Total pembelian:")); totals.add(lblTotalKasir);
        totals.add(new JLabel("Jumlah pembayaran:")); totals.add(txtBayarKasir);
        totals.add(new JLabel("Jumlah Kembalian:")); totals.add(lblKembaliKasir);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnUbah = new JButton("Ubah");
        JButton btnSimpan = new JButton("Simpan");
        JButton btnLihat = new JButton("Lihat");
        JButton btnCetak = new JButton("Cetak");
        btns.add(btnUbah); btns.add(btnSimpan); btns.add(btnLihat); btns.add(btnCetak);

        bottom.add(totals, BorderLayout.CENTER);
        bottom.add(btns, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // Actions
        btnNambah.addActionListener(e -> {
            String input = txtInput.getText().toLowerCase();
            int qty;
            try { qty = Integer.parseInt(txtQty.getText()); } catch(Exception ex) { qty = 1; }
            
            Barang found = null;
            for(Barang b : Database.listBarang) {
                if(b.kode.toLowerCase().equals(input) || b.nama.toLowerCase().contains(input)) {
                    found = b; break;
                }
            }
            if(found != null) {
                if(found.stok >= qty) {
                    double sub = found.hargaJual * qty;
                    modelKasir.addRow(new Object[]{modelKasir.getRowCount()+1, qty, found.nama, Utils.formatRupiah(found.hargaJual), Utils.formatRupiah(sub)});
                    hitungTotalKasir();
                    txtInput.setText(""); txtQty.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Stok tidak mencukupi! Sisa: " + found.stok);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Barang tidak ditemukan!");
            }
        });

        txtBayarKasir.addActionListener(e -> {
            try {
                double bayar = Double.parseDouble(txtBayarKasir.getText());
                double kembali = bayar - totalBelanjaKasir;
                lblKembaliKasir.setText(Utils.formatRupiah(kembali));
            } catch(Exception ex) { }
        });

        btnUbah.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                String newQtyStr = JOptionPane.showInputDialog("Masukkan jumlah baru:");
                try {
                    int newQty = Integer.parseInt(newQtyStr);
                    String nama = modelKasir.getValueAt(row, 2).toString();
                    double harga = Utils.parseRupiah(modelKasir.getValueAt(row, 3).toString());
                    double newSub = newQty * harga;
                    modelKasir.setValueAt(newQty, row, 1);
                    modelKasir.setValueAt(Utils.formatRupiah(newSub), row, 4);
                    hitungTotalKasir();
                } catch(Exception ex) { }
            }
        });

        btnSimpan.addActionListener(e -> {
            if(modelKasir.getRowCount() == 0) return;
            try {
                double bayar = Double.parseDouble(txtBayarKasir.getText());
                if(bayar < totalBelanjaKasir) {
                    JOptionPane.showMessageDialog(this, "Pembayaran kurang!"); return;
                }
                
                String trxId = "TRX" + System.currentTimeMillis();
                Date now = new Date();
                
                try(PrintWriter pw = new PrintWriter(new FileWriter(Database.FILE_TRANSAKSI, true))) {
                    pw.println(new Transaksi(trxId, now, totalBelanjaKasir).toCSV());
                }
                try(PrintWriter pw = new PrintWriter(new FileWriter(Database.FILE_DETAIL_TRANSAKSI, true))) {
                    for(int i=0; i<modelKasir.getRowCount(); i++) {
                        String nama = modelKasir.getValueAt(i, 2).toString();
                        int qty = (int) modelKasir.getValueAt(i, 1);
                        double harga = Utils.parseRupiah(modelKasir.getValueAt(i, 3).toString());
                        
                        String kode = "";
                        for(Barang b : Database.listBarang) { if(b.nama.equals(nama)) { kode = b.kode; b.stok -= qty; break; } }
                        
                        pw.println(new DetailTransaksi(trxId, kode, nama, qty, harga).toCSV());
                    }
                }
                Database.simpanStok(); 
                JOptionPane.showMessageDialog(this, "Transaksi Berhasil Disimpan!");
                modelKasir.setRowCount(0);
                hitungTotalKasir();
                txtBayarKasir.setText("");
                lblKembaliKasir.setText("Rp 0");
                
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this, "Masukkan jumlah pembayaran yang valid.");
            }
        });

        btnLihat.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Ada " + modelKasir.getRowCount() + " item di keranjang saat ini.");
        });

        btnCetak.addActionListener(e -> {
            try(PrintWriter pw = new PrintWriter(new FileWriter("struk_terakhir.txt"))) {
                pw.println("==================================");
                pw.println("      TOKO KASIR GRAMEDIA         ");
                pw.println("==================================");
                for(int i=0; i<modelKasir.getRowCount(); i++) {
                    pw.println(modelKasir.getValueAt(i, 2) + " x" + modelKasir.getValueAt(i, 1));
                    pw.println("  " + modelKasir.getValueAt(i, 4));
                }
                pw.println("----------------------------------");
                pw.println("Total : " + Utils.formatRupiah(totalBelanjaKasir));
                pw.println("Bayar : " + txtBayarKasir.getText());
                pw.println("Kembali: " + lblKembaliKasir.getText());
                JOptionPane.showMessageDialog(this, "Struk dicetak ke struk_terakhir.txt");
            } catch(Exception ex) {}
        });
    }

    private void hitungTotalKasir() {
        totalBelanjaKasir = 0;
        for(int i=0; i<modelKasir.getRowCount(); i++) {
            totalBelanjaKasir += Utils.parseRupiah(modelKasir.getValueAt(i, 4).toString());
            modelKasir.setValueAt(i+1, i, 0); // Update numbering
        }
        lblTotalKasir.setText(Utils.formatRupiah(totalBelanjaKasir));
    }
}
