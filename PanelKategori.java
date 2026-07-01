package tokokelontong;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PanelKategori extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtId, txtNama, txtKeterangan;

    public PanelKategori() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel judul = new JLabel("Data Kategori");
        judul.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(judul, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Nama Kategori", "Keterangan"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        txtId = new JTextField(); txtId.setEditable(false);
        txtNama = new JTextField();
        txtKeterangan = new JTextField();

        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Nama Kategori:")); form.add(txtNama);
        form.add(new JLabel("Keterangan:")); form.add(txtKeterangan);

        JPanel tombol = new JPanel();
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        tombol.add(btnTambah); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih);
        form.add(tombol);

        add(form, BorderLayout.SOUTH);

        tampilkanData();

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtNama.setText(model.getValueAt(row, 1).toString());
                txtKeterangan.setText(String.valueOf(model.getValueAt(row, 2)));
            }
        });

        btnTambah.addActionListener(e -> tambahData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnBersih.addActionListener(e -> bersihkanForm());
    }

    private void tampilkanData() {
        model.setRowCount(0);
        String sql = "SELECT * FROM kategori";
        try (Connection conn = Koneksi.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_kategori"),
                    rs.getString("nama_kategori"),
                    rs.getString("keterangan")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data: " + ex.getMessage());
        }
    }

    private void tambahData() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori wajib diisi");
            return;
        }
        String sql = "INSERT INTO kategori (nama_kategori, keterangan) VALUES (?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtNama.getText());
            ps.setString(2, txtKeterangan.getText());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan");
            tampilkanData();
            bersihkanForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah data: " + ex.getMessage());
        }
    }

    private void ubahData() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        String sql = "UPDATE kategori SET nama_kategori=?, keterangan=? WHERE id_kategori=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtNama.getText());
            ps.setString(2, txtKeterangan.getText());
            ps.setInt(3, Integer.parseInt(txtId.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil diubah");
            tampilkanData();
            bersihkanForm();
        } catch (SQLException ex) {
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

        String sql = "DELETE FROM kategori WHERE id_kategori=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtId.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus");
            tampilkanData();
            bersihkanForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data (kemungkinan masih dipakai di tabel produk): " + ex.getMessage());
        }
    }

    private void bersihkanForm() {
        txtId.setText("");
        txtNama.setText("");
        txtKeterangan.setText("");
        table.clearSelection();
    }
}
