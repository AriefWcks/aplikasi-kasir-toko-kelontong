package tokokelontong;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class PanelTransaksi extends JPanel {
    private int idUser;

    private JTable tabelRiwayat;
    private DefaultTableModel modelRiwayat;

    private JTable tabelKeranjang;
    private DefaultTableModel modelKeranjang;

    private JComboBox<String> cbPelanggan, cbProduk;
    private JTextField txtJumlah;
    private JLabel lblTotal;

    private Map<String, Integer> mapPelanggan;
    private Map<String, Integer> mapProduk;
    private Map<String, Double> hargaProduk;

    private double totalBayar = 0;

    public PanelTransaksi(int idUser) {
        this.idUser = idUser;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel judul = new JLabel("Transaksi Penjualan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(judul, BorderLayout.NORTH);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Transaksi Baru", buatPanelTransaksiBaru());
        tab.addTab("Riwayat Transaksi", buatPanelRiwayat());
        add(tab, BorderLayout.CENTER);

        muatPelanggan();
        muatProduk();
        tampilkanRiwayat();
    }

    // ============== PANEL TRANSAKSI BARU ==============
    private JPanel buatPanelTransaksiBaru() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel atas = new JPanel(new GridLayout(3, 4, 5, 5));
        cbPelanggan = new JComboBox<>();
        cbProduk = new JComboBox<>();
        txtJumlah = new JTextField();
        JButton btnTambahItem = new JButton("Tambah ke Keranjang");

        atas.add(new JLabel("Pelanggan:")); atas.add(cbPelanggan);
        atas.add(new JLabel("Produk:")); atas.add(cbProduk);
        atas.add(new JLabel("Jumlah:")); atas.add(txtJumlah);
        atas.add(new JLabel("")); atas.add(btnTambahItem);

        panel.add(atas, BorderLayout.NORTH);

        modelKeranjang = new DefaultTableModel(new Object[]{"Produk", "Harga Satuan", "Jumlah", "Subtotal"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tabelKeranjang = new JTable(modelKeranjang);
        panel.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        lblTotal = new JLabel("Total: Rp 0");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton btnSimpan = new JButton("Simpan Transaksi");
        JButton btnBatal = new JButton("Batalkan");

        JPanel tombolBawah = new JPanel();
        tombolBawah.add(btnSimpan);
        tombolBawah.add(btnBatal);

        bawah.add(lblTotal, BorderLayout.WEST);
        bawah.add(tombolBawah, BorderLayout.EAST);
        panel.add(bawah, BorderLayout.SOUTH);

        btnTambahItem.addActionListener(e -> tambahKeKeranjang());
        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnBatal.addActionListener(e -> bersihkanKeranjang());

        return panel;
    }

    private void muatPelanggan() {
        mapPelanggan = new LinkedHashMap<>();
        cbPelanggan.removeAllItems();
        String sql = "SELECT * FROM pelanggan";
        try (Connection conn = Koneksi.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                mapPelanggan.put(rs.getString("nama_pelanggan"), rs.getInt("id_pelanggan"));
                cbPelanggan.addItem(rs.getString("nama_pelanggan"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pelanggan: " + ex.getMessage());
        }
    }

    private void muatProduk() {
        mapProduk = new LinkedHashMap<>();
        hargaProduk = new LinkedHashMap<>();
        cbProduk.removeAllItems();
        String sql = "SELECT * FROM produk WHERE stok > 0";
        try (Connection conn = Koneksi.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String nama = rs.getString("nama_produk");
                mapProduk.put(nama, rs.getInt("id_produk"));
                hargaProduk.put(nama, rs.getDouble("harga_jual"));
                cbProduk.addItem(nama);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat produk: " + ex.getMessage());
        }
    }

    private void tambahKeKeranjang() {
        if (cbProduk.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Tidak ada produk tersedia");
            return;
        }
        String namaProduk = cbProduk.getSelectedItem().toString();
        int jumlah;
        try {
            jumlah = Integer.parseInt(txtJumlah.getText());
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka lebih dari 0");
            return;
        }

        double harga = hargaProduk.get(namaProduk);
        double subtotal = harga * jumlah;

        modelKeranjang.addRow(new Object[]{namaProduk, harga, jumlah, subtotal});
        totalBayar += subtotal;
        lblTotal.setText("Total: Rp " + String.format("%,.0f", totalBayar));
        txtJumlah.setText("");
    }

    private void simpanTransaksi() {
        if (modelKeranjang.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong");
            return;
        }

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            int idPelanggan = mapPelanggan.get(cbPelanggan.getSelectedItem().toString());

            String sqlTransaksi = "INSERT INTO transaksi (id_pelanggan, id_user, total_bayar) VALUES (?, ?, ?)";
            PreparedStatement psTransaksi = conn.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS);
            psTransaksi.setInt(1, idPelanggan);
            psTransaksi.setInt(2, idUser);
            psTransaksi.setDouble(3, totalBayar);
            psTransaksi.executeUpdate();

            ResultSet keys = psTransaksi.getGeneratedKeys();
            int idTransaksi = 0;
            if (keys.next()) idTransaksi = keys.getInt(1);

            String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, id_produk, jumlah, harga_satuan, subtotal) VALUES (?,?,?,?,?)";
            String sqlUpdateStok = "UPDATE produk SET stok = stok - ? WHERE nama_produk = ?";
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok);

            for (int i = 0; i < modelKeranjang.getRowCount(); i++) {
                String namaProduk = modelKeranjang.getValueAt(i, 0).toString();
                double harga = (double) modelKeranjang.getValueAt(i, 1);
                int jumlah = (int) modelKeranjang.getValueAt(i, 2);
                double subtotal = (double) modelKeranjang.getValueAt(i, 3);
                int idProduk = mapProduk.get(namaProduk);

                psDetail.setInt(1, idTransaksi);
                psDetail.setInt(2, idProduk);
                psDetail.setInt(3, jumlah);
                psDetail.setDouble(4, harga);
                psDetail.setDouble(5, subtotal);
                psDetail.addBatch();

                psStok.setInt(1, jumlah);
                psStok.setString(2, namaProduk);
                psStok.addBatch();
            }
            psDetail.executeBatch();
            psStok.executeBatch();

            conn.commit();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan");
            bersihkanKeranjang();
            muatProduk();
            tampilkanRiwayat();
        } catch (Exception ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi: " + ex.getMessage());
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    private void bersihkanKeranjang() {
        modelKeranjang.setRowCount(0);
        totalBayar = 0;
        lblTotal.setText("Total: Rp 0");
    }

    // ============== PANEL RIWAYAT ==============
    private JPanel buatPanelRiwayat() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        modelRiwayat = new DefaultTableModel(new Object[]{"ID Transaksi", "Tanggal", "Pelanggan", "Kasir", "Total Bayar"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tabelRiwayat = new JTable(modelRiwayat);
        panel.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> tampilkanRiwayat());
        JPanel bawah = new JPanel();
        bawah.add(btnRefresh);
        panel.add(bawah, BorderLayout.SOUTH);

        return panel;
    }

    private void tampilkanRiwayat() {
        modelRiwayat.setRowCount(0);
        String sql = "SELECT t.id_transaksi, t.tanggal, p.nama_pelanggan, u.nama_lengkap, t.total_bayar " +
                     "FROM transaksi t " +
                     "JOIN pelanggan p ON t.id_pelanggan = p.id_pelanggan " +
                     "JOIN users u ON t.id_user = u.id_user " +
                     "ORDER BY t.id_transaksi DESC";
        try (Connection conn = Koneksi.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                modelRiwayat.addRow(new Object[]{
                    rs.getInt("id_transaksi"),
                    rs.getTimestamp("tanggal"),
                    rs.getString("nama_pelanggan"),
                    rs.getString("nama_lengkap"),
                    rs.getDouble("total_bayar")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil riwayat transaksi: " + ex.getMessage());
        }
    }
}
