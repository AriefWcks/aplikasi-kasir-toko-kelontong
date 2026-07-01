package tokokelontong;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class PanelProduk extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtId, txtKode, txtNama, txtHargaBeli, txtHargaJual, txtStok, txtSatuan;
    private JComboBox<String> cbKategori;
    private Map<String, Integer> mapKategori; // nama kategori -> id_kategori

    public PanelProduk() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel judul = new JLabel("Data Produk");
        judul.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(judul, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Kode", "Nama Produk", "Kategori", "Harga Beli", "Harga Jual", "Stok", "Satuan"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(8, 2, 5, 5));
        txtId = new JTextField(); txtId.setEditable(false);
        txtKode = new JTextField();
        txtNama = new JTextField();
        cbKategori = new JComboBox<>();
        txtHargaBeli = new JTextField();
        txtHargaJual = new JTextField();
        txtStok = new JTextField();
        txtSatuan = new JTextField();

        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Kode Produk:")); form.add(txtKode);
        form.add(new JLabel("Nama Produk:")); form.add(txtNama);
        form.add(new JLabel("Kategori:")); form.add(cbKategori);
        form.add(new JLabel("Harga Beli:")); form.add(txtHargaBeli);
        form.add(new JLabel("Harga Jual:")); form.add(txtHargaJual);
        form.add(new JLabel("Stok:")); form.add(txtStok);
        form.add(new JLabel("Satuan:")); form.add(txtSatuan);

        JPanel tombol = new JPanel();
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        tombol.add(btnTambah); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih);

        JPanel selatan = new JPanel(new BorderLayout());
        selatan.add(form, BorderLayout.CENTER);
        selatan.add(tombol, BorderLayout.SOUTH);
        add(selatan, BorderLayout.SOUTH);

        muatKategori();
        tampilkanData();

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtKode.setText(model.getValueAt(row, 1).toString());
                txtNama.setText(model.getValueAt(row, 2).toString());
                cbKategori.setSelectedItem(model.getValueAt(row, 3).toString());
                txtHargaBeli.setText(model.getValueAt(row, 4).toString());
                txtHargaJual.setText(model.getValueAt(row, 5).toString());
                txtStok.setText(model.getValueAt(row, 6).toString());
                txtSatuan.setText(model.getValueAt(row, 7).toString());
            }
        });

        btnTambah.addActionListener(e -> tambahData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnBersih.addActionListener(e -> bersihkanForm());
    }

    private void muatKategori() {
        mapKategori = new LinkedHashMap<>();
        cbKategori.removeAllItems();
        String sql = "SELECT * FROM kategori";
        try (Connection conn = Koneksi.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String nama = rs.getString("nama_kategori");
                mapKategori.put(nama, rs.getInt("id_kategori"));
                cbKategori.addItem(nama);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat kategori: " + ex.getMessage());
        }
    }

    private void tampilkanData() {
        model.setRowCount(0);
        String sql = "SELECT p.*, k.nama_kategori FROM produk p JOIN kategori k ON p.id_kategori = k.id_kategori";
        try (Connection conn = Koneksi.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_produk"),
                    rs.getString("kode_produk"),
                    rs.getString("nama_produk"),
                    rs.getString("nama_kategori"),
                    rs.getDouble("harga_beli"),
                    rs.getDouble("harga_jual"),
                    rs.getInt("stok"),
                    rs.getString("satuan")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data: " + ex.getMessage());
        }
    }

    private void tambahData() {
        if (txtNama.getText().trim().isEmpty() || txtKode.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode dan nama produk wajib diisi");
            return;
        }
        String sql = "INSERT INTO produk (id_kategori, kode_produk, nama_produk, harga_beli, harga_jual, stok, satuan) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mapKategori.get(cbKategori.getSelectedItem().toString()));
            ps.setString(2, txtKode.getText());
            ps.setString(3, txtNama.getText());
            ps.setDouble(4, Double.parseDouble(txtHargaBeli.getText()));
            ps.setDouble(5, Double.parseDouble(txtHargaJual.getText()));
            ps.setInt(6, Integer.parseInt(txtStok.getText()));
            ps.setString(7, txtSatuan.getText());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan");
            tampilkanData();
            bersihkanForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah data: " + ex.getMessage());
        }
    }

    private void ubahData() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        String sql = "UPDATE produk SET id_kategori=?, kode_produk=?, nama_produk=?, harga_beli=?, harga_jual=?, stok=?, satuan=? WHERE id_produk=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mapKategori.get(cbKategori.getSelectedItem().toString()));
            ps.setString(2, txtKode.getText());
            ps.setString(3, txtNama.getText());
            ps.setDouble(4, Double.parseDouble(txtHargaBeli.getText()));
            ps.setDouble(5, Double.parseDouble(txtHargaJual.getText()));
            ps.setInt(6, Integer.parseInt(txtStok.getText()));
            ps.setString(7, txtSatuan.getText());
            ps.setInt(8, Integer.parseInt(txtId.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil diubah");
            tampilkanData();
            bersihkanForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah data: " + ex.getMessage());
        }
    }

    private void hapusData() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        int pilih = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (pilih != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM produk WHERE id_produk=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtId.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus");
            tampilkanData();
            bersihkanForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + ex.getMessage());
        }
    }

    private void bersihkanForm() {
        txtId.setText(""); txtKode.setText(""); txtNama.setText("");
        txtHargaBeli.setText(""); txtHargaJual.setText(""); txtStok.setText(""); txtSatuan.setText("");
        table.clearSelection();
    }
}
