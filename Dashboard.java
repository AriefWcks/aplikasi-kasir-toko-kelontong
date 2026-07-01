package tokokelontong;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {
    private JPanel panelKonten;
    private int idUserLogin;

    public Dashboard(String namaUser, int idUser) {
        this.idUserLogin = idUser;
        setTitle("Dashboard - Toko Kelontong");
        setSize(950, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JLabel lblHeader = new JLabel("   Selamat datang, " + namaUser);
        lblHeader.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblHeader.setPreferredSize(new Dimension(100, 40));
        lblHeader.setOpaque(true);
        lblHeader.setBackground(new Color(52, 73, 94));
        lblHeader.setForeground(Color.WHITE);
        add(lblHeader, BorderLayout.NORTH);

        // Sidebar menu
        JPanel panelMenu = new JPanel();
        panelMenu.setLayout(new GridLayout(6, 1, 5, 5));
        panelMenu.setPreferredSize(new Dimension(170, 0));
        panelMenu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnKategori = new JButton("Kategori");
        JButton btnProduk = new JButton("Produk");
        JButton btnTransaksi = new JButton("Transaksi");
        JButton btnPelanggan = new JButton("Pelanggan");
        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(231, 76, 60));
        btnLogout.setForeground(Color.WHITE);

        panelMenu.add(btnKategori);
        panelMenu.add(btnProduk);
        panelMenu.add(btnTransaksi);
        panelMenu.add(btnPelanggan);
        panelMenu.add(btnLogout);
        add(panelMenu, BorderLayout.WEST);

        // Konten tengah: panel akan dibangun ulang setiap kali menu diklik,
        // supaya data (termasuk dropdown kategori) selalu terbaru dari database
        panelKonten = new JPanel(new BorderLayout());
        add(panelKonten, BorderLayout.CENTER);

        btnKategori.addActionListener(e -> tampilkanPanel(new PanelKategori()));
        btnProduk.addActionListener(e -> tampilkanPanel(new PanelProduk()));
        btnTransaksi.addActionListener(e -> tampilkanPanel(new PanelTransaksi(idUserLogin)));
        btnPelanggan.addActionListener(e -> tampilkanPanel(new PanelPelanggan()));

        btnLogout.addActionListener(e -> {
            int pilih = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
            if (pilih == JOptionPane.YES_OPTION) {
                new Login().setVisible(true);
                this.dispose();
            }
        });

        // Tampilkan menu kategori saat pertama kali dibuka
        tampilkanPanel(new PanelKategori());
    }

    // Mengganti isi panel konten dengan panel yang baru dibuat (data selalu fresh)
    private void tampilkanPanel(JPanel panelBaru) {
        panelKonten.removeAll();
        panelKonten.add(panelBaru, BorderLayout.CENTER);
        panelKonten.revalidate();
        panelKonten.repaint();
    }
}