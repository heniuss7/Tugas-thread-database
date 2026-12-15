import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// Tampilan GUI CRUD menu kopi
// Pola: klik tombol -> disable tombol + label "Saving..." -> DB jalan di thread -> invokeLater -> update GUI
public class MenuApp extends JFrame {

    MenuDAO dao = new MenuDAO();

    JTextField txtId = new JTextField();
    JTextField txtNama = new JTextField();
    JTextField txtKategori = new JTextField();
    JTextField txtHarga = new JTextField();
    JTextField txtStok = new JTextField();

    JButton btnSimpan = new JButton("Simpan");
    JButton btnUbah = new JButton("Ubah");
    JButton btnHapus = new JButton("Hapus");
    JButton btnBersih = new JButton("Bersihkan");

    JLabel lblStatus = new JLabel("Siap");

    DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Nama Menu", "Kategori", "Harga", "Stok" }, 0);
    JTable table = new JTable(model);

    public MenuApp() {
        setTitle("CRUD Menu Kopi Kenangan");
        setSize(650, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // panel form
        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.add(new JLabel("ID Menu"));
        form.add(txtId);
        form.add(new JLabel("Nama Menu"));
        form.add(txtNama);
        form.add(new JLabel("Kategori"));
        form.add(txtKategori);
        form.add(new JLabel("Harga"));
        form.add(txtHarga);
        form.add(new JLabel("Stok"));
        form.add(txtStok);

        // panel tombol
        JPanel panelTombol = new JPanel();
        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(panelTombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        // event tombol
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());

        // klik baris tabel -> isi form
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtNama.setText(model.getValueAt(row, 1).toString());
                Object kat = model.getValueAt(row, 2);
                txtKategori.setText(kat == null ? "" : kat.toString());
                txtHarga.setText(model.getValueAt(row, 3).toString());
                txtStok.setText(model.getValueAt(row, 4).toString());
            }
        });

        tampilData();
    }

    // aktif/nonaktifkan semua tombol
    void setTombol(boolean aktif) {
        btnSimpan.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnBersih.setEnabled(aktif);
    }

    void bersihkan() {
        txtId.setText("");
        txtNama.setText("");
        txtKategori.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        table.clearSelection();
    }

    // READ: ambil data di thread, tampilkan di tabel lewat invokeLater
    void tampilData() {
        lblStatus.setText("Loading...");
        new Thread(() -> {
            try {
                ArrayList<Object[]> data = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Object[] row : data) {
                        model.addRow(row);
                    }
                    lblStatus.setText("Data dimuat: " + data.size() + " baris");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> lblStatus.setText("Gagal memuat data: " + ex.getMessage()));
            }
        }).start();
    }

    // CREATE
    void simpan() {
        final String id = txtId.getText().trim();
        final String nama = txtNama.getText().trim();
        final String kategori = txtKategori.getText().trim();
        final int harga;
        final int stok;

        if (id.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID dan Nama menu harus diisi!");
            return;
        }
        try {
            harga = Integer.parseInt(txtHarga.getText().trim());
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus angka!");
            return;
        }

        setTombol(false); // disable tombol
        lblStatus.setText("Saving..."); // tampilkan label Saving...

        new Thread(() -> { // proses database di thread
            try {
                Thread.sleep(1500); // jeda supaya "Saving..." terlihat
                dao.insert(id, nama, kategori, harga, stok);

                SwingUtilities.invokeLater(() -> { // kembali ke GUI
                    lblStatus.setText("Data berhasil disimpan");
                    setTombol(true);
                    bersihkan();
                    tampilData();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal menyimpan: " + ex.getMessage());
                    setTombol(true);
                });
            }
        }).start();
    }

    // UPDATE
    void ubah() {
        final String id = txtId.getText().trim();
        final String nama = txtNama.getText().trim();
        final String kategori = txtKategori.getText().trim();
        final int harga;
        final int stok;

        if (id.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diubah!");
            return;
        }
        try {
            harga = Integer.parseInt(txtHarga.getText().trim());
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus angka!");
            return;
        }

        setTombol(false);
        lblStatus.setText("Updating...");

        new Thread(() -> {
            try {
                Thread.sleep(1500);
                dao.update(id, nama, kategori, harga, stok);

                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Data berhasil diubah");
                    setTombol(true);
                    bersihkan();
                    tampilData();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal mengubah: " + ex.getMessage());
                    setTombol(true);
                });
            }
        }).start();
    }

    // DELETE
    void hapus() {
        final String id = txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!");
            return;
        }
        int pilih = JOptionPane.showConfirmDialog(this, "Hapus menu " + id + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }

        setTombol(false);
        lblStatus.setText("Deleting...");

        new Thread(() -> {
            try {
                Thread.sleep(1500);
                dao.delete(id);

                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Data berhasil dihapus");
                    setTombol(true);
                    bersihkan();
                    tampilData();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal menghapus: " + ex.getMessage());
                    setTombol(true);
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MenuApp().setVisible(true));
    }
}