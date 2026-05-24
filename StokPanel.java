import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

public class StokPanel extends JPanel {
    private DefaultTableModel modelStok;
    private JTextField txtKode, txtNama, txtHargaD, txtHargaJ, txtStok;

    public StokPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("Kelola Stok Barang"));

        // Form
        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        txtKode = new JTextField();
        txtNama = new JTextField();
        txtHargaD = new JTextField();
        txtHargaJ = new JTextField();
        txtStok = new JTextField();

        form.add(new JLabel("Kode Barang:")); form.add(txtKode);
        form.add(new JLabel("Nama Barang:")); form.add(txtNama);
        form.add(new JLabel("Harga Dasar:")); form.add(txtHargaD);
        form.add(new JLabel("Harga Jual:")); form.add(txtHargaJ);
        form.add(new JLabel("Jumlah Stok:")); form.add(txtStok);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Nambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnSimpan = new JButton("Simpan");
        JButton btnLihat = new JButton("Lihat");
        JButton btnCetak = new JButton("Cetak");

        btnPanel.add(btnTambah); btnPanel.add(btnUbah); btnPanel.add(btnHapus);
        btnPanel.add(btnSimpan); btnPanel.add(btnLihat); btnPanel.add(btnCetak);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(btnPanel, BorderLayout.SOUTH);

        // Table
        String[] cols = {"No", "Kode", "Nama Barang", "Harga Dasar", "Harga Jual", "Stok"};
        modelStok = new DefaultTableModel(cols, 0);
        JTable table = new JTable(modelStok);
        
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                txtKode.setText(modelStok.getValueAt(row, 1).toString());
                txtNama.setText(modelStok.getValueAt(row, 2).toString());
                txtHargaD.setText(modelStok.getValueAt(row, 3).toString());
                txtHargaJ.setText(modelStok.getValueAt(row, 4).toString());
                txtStok.setText(modelStok.getValueAt(row, 5).toString());
            }
        });

        btnTambah.addActionListener(e -> {
            try {
                Database.listBarang.add(new Barang(txtKode.getText(), txtNama.getText(), 
                    Double.parseDouble(txtHargaD.getText()), Double.parseDouble(txtHargaJ.getText()), 
                    Integer.parseInt(txtStok.getText())));
                refreshTableStok();
                clearForm();
            } catch(Exception ex) { JOptionPane.showMessageDialog(this, "Input tidak valid!"); }
        });

        btnUbah.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                try {
                    Barang b = Database.listBarang.get(row);
                    b.kode = txtKode.getText();
                    b.nama = txtNama.getText();
                    b.hargaDasar = Double.parseDouble(txtHargaD.getText());
                    b.hargaJual = Double.parseDouble(txtHargaJ.getText());
                    b.stok = Integer.parseInt(txtStok.getText());
                    refreshTableStok();
                    clearForm();
                } catch(Exception ex) { JOptionPane.showMessageDialog(this, "Input tidak valid!"); }
            } else { JOptionPane.showMessageDialog(this, "Pilih barang di tabel terlebih dahulu!"); }
        });

        btnHapus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                Database.listBarang.remove(row);
                refreshTableStok();
                clearForm();
            }
        });

        btnSimpan.addActionListener(e -> {
            Database.simpanStok();
            JOptionPane.showMessageDialog(this, "Data stok berhasil disimpan!");
        });

        btnLihat.addActionListener(e -> {
            Database.loadStok();
            refreshTableStok();
        });

        btnCetak.addActionListener(e -> {
            try (PrintWriter pw = new PrintWriter(new FileWriter("cetak_stok.txt"))) {
                pw.println("=== LAPORAN STOK BARANG ===");
                for(int i=0; i<Database.listBarang.size(); i++) {
                    Barang b = Database.listBarang.get(i);
                    pw.println((i+1) + ". " + b.nama + " | Qty: " + b.stok + " | Harga: " + Utils.formatRupiah(b.hargaJual));
                }
                JOptionPane.showMessageDialog(this, "Stok berhasil dicetak ke cetak_stok.txt");
            } catch(Exception ex) { ex.printStackTrace(); }
        });

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void clearForm() {
        txtKode.setText(""); txtNama.setText(""); txtHargaD.setText(""); txtHargaJ.setText(""); txtStok.setText("");
    }

    public void refreshTableStok() {
        modelStok.setRowCount(0);
        for(int i=0; i<Database.listBarang.size(); i++) {
            Barang b = Database.listBarang.get(i);
            modelStok.addRow(new Object[]{i+1, b.kode, b.nama, b.hargaDasar, b.hargaJual, b.stok});
        }
    }
}
