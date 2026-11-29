/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.view;

/**
 * @author HERNAWATI
 * Atribusi AI: Tata letak komponen Swing GUI (JTabbedPane, GridBagLayout), DocumentListener
 * pencarian real-time, serta integrasi pemanggilan SwingWorker pada kelas MainFrame disusun
 * dengan bantuan AI (Google Gemini) untuk membangun antarmuka desktop yang responsif.
 */
import sikompens.controller.KompensasiController;
import sikompens.exception.KompensasiException;
import sikompens.model.Dosen;
import sikompens.model.Mahasiswa;
import sikompens.model.PekerjaanKompensasi;
import sikompens.util.ExportCsvWorker;
import sikompens.util.HasilOperasi;
import sikompens.util.PemantauTanggunganWorker;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {
    private final KompensasiController controller = new KompensasiController();
    private List<PekerjaanKompensasi> daftarKompensasiSaatIni = new ArrayList<>();
    private PemantauTanggunganWorker pemantauWorker;

    // Komponen Tab 1: Transaksi Kompensasi
    private JComboBox<Mahasiswa> cmbMahasiswa;
    private JLabel lblInfoSisaJam;
    private JComboBox<String> cmbJenis;
    private JTextField txtNamaPekerjaan;
    private JTextField txtDurasiJam;
    private JTextField txtMataKuliah;
    private JComboBox<Dosen> cmbDosen;
    private JTextField txtLokasiLab;

    private JTextField txtCari;
    private JComboBox<String> cmbFilterJenis;
    private JCheckBox chkUrutJamTerbanyak;
    private JTable tblKompensasi;
    private DefaultTableModel modelKompensasi;
    private JLabel lblStatistikFooter;
    private JLabel lblPemantauThread;
    private PekerjaanKompensasi selectedKompensasi = null;

    // Komponen Tab 2: Master Mahasiswa & Dosen
    private JTextField txtNimMhs, txtNamaMhs, txtKelasMhs, txtAlphaMhs;
    private JTable tblMahasiswa;
    private DefaultTableModel modelMahasiswa;

    private JTextField txtNipDosen, txtNamaDosen, txtBidangDosen;
    private JTable tblDosen;
    private DefaultTableModel modelDosen;

    public MainFrame() {
        setTitle("SI-KOMPENS — Sistem Informasi Manajemen Jam Kompensasi Mahasiswa (Politeknik Negeri Medan)");
        setSize(1220, 740);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        initUI();
        muatSemuaData();
        mulaiThreadPemantau();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (pemantauWorker != null) {
                    pemantauWorker.hentikan();
                }
                dispose();
                System.exit(0);
            }
        });
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        // Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(24, 58, 109));
        headerPanel.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lblTitle = new JLabel("SI-KOMPENS POLMED");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Sistem Informasi Manajemen & Verifikasi Jam Kompensasi Mahasiswa D-4 TRPL");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(210, 225, 245));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.addTab("1. Manajemen & Verifikasi Kompensasi", buildTabKompensasi());
        tabbedPane.addTab("2. Data Master Mahasiswa & Dosen", buildTabMaster());
        add(tabbedPane, BorderLayout.CENTER);

        // Footer Status (Rekap Map & Status Multithreading)
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBorder(new EmptyBorder(6, 16, 8, 16));
        footerPanel.setBackground(new Color(240, 243, 248));
        lblStatistikFooter = new JLabel("Total Tugas: 0 | Potensi Pengurangan Jam — Akademik: 0 Jam | Fasilitas: 0 Jam");
        lblStatistikFooter.setFont(new Font("SansSerif", Font.BOLD, 12));

        lblPemantauThread = new JLabel("Pemantau Aktif...");
        lblPemantauThread.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPemantauThread.setForeground(new Color(24, 95, 55));

        footerPanel.add(lblStatistikFooter, BorderLayout.WEST);
        footerPanel.add(lblPemantauThread, BorderLayout.EAST);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel buildTabKompensasi() {
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // --- PANEL KIRI: FORM INPUT ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(375, 0));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 195, 215)),
                "Form Pengajuan Pekerjaan Kompensasi",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 13)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        cmbMahasiswa = new JComboBox<>();
        cmbMahasiswa.addActionListener(e -> updateLabelSisaJamMahasiswa());
        lblInfoSisaJam = new JLabel("Sisa Tanggungan Kompensasi: - Jam");
        lblInfoSisaJam.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblInfoSisaJam.setForeground(new Color(180, 40, 40));

        cmbJenis = new JComboBox<>(new String[]{"AKADEMIK", "FASILITAS"});
        cmbJenis.addActionListener(e -> toggleFieldJenis());

        txtNamaPekerjaan = new JTextField();
        txtDurasiJam = new JTextField();
        txtMataKuliah = new JTextField();
        cmbDosen = new JComboBox<>();
        txtLokasiLab = new JTextField();

        int row = 0;
        addFormRow(formPanel, gbc, row++, "Mahasiswa:", cmbMahasiswa);
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        formPanel.add(lblInfoSisaJam, gbc);
        gbc.gridwidth = 1;

        addFormRow(formPanel, gbc, row++, "Jenis Kompensasi:", cmbJenis);
        addFormRow(formPanel, gbc, row++, "Nama Pekerjaan:", txtNamaPekerjaan);
        addFormRow(formPanel, gbc, row++, "Durasi Dasar (Jam):", txtDurasiJam);
        addFormRow(formPanel, gbc, row++, "Mata Kuliah (Akademik):", txtMataKuliah);
        addFormRow(formPanel, gbc, row++, "Dosen Pengampu:", cmbDosen);
        addFormRow(formPanel, gbc, row++, "Lokasi Lab (Fasilitas):", txtLokasiLab);

        JPanel btnFormPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        JButton btnSimpan = new JButton("Tambah Tugas");
        btnSimpan.setBackground(new Color(28, 115, 70));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.addActionListener(e -> aksiTambahKompensasi());

        JButton btnUbah = new JButton("Simpan Perubahan");
        btnUbah.addActionListener(e -> aksiUbahKompensasi());

        JButton btnHapus = new JButton("Hapus Terpilih");
        btnHapus.setBackground(new Color(175, 45, 45));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.addActionListener(e -> aksiHapusKompensasi());

        JButton btnClear = new JButton("Bersihkan Form");
        btnClear.addActionListener(e -> bersihkanFormKompensasi());

        btnFormPanel.add(btnSimpan);
        btnFormPanel.add(btnUbah);
        btnFormPanel.add(btnHapus);
        btnFormPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 8, 6, 8);
        formPanel.add(btnFormPanel, gbc);

        gbc.gridy = row; gbc.weighty = 1.0;
        formPanel.add(new JLabel(), gbc);

        mainPanel.add(formPanel, BorderLayout.WEST);

        // --- PANEL KANAN: TABEL & AKSI ---
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 195, 215)),
                "Daftar Pekerjaan Kompensasi Mahasiswa",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 13)
        ));

        // Filter Bar dengan DocumentListener real-time
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        txtCari = new JTextField(16);
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshTabelKompensasi(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshTabelKompensasi(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTabelKompensasi(); }
        });

        cmbFilterJenis = new JComboBox<>(new String[]{"SEMUA", "AKADEMIK", "FASILITAS"});
        cmbFilterJenis.addActionListener(e -> refreshTabelKompensasi());

        chkUrutJamTerbanyak = new JCheckBox("Urutkan Konversi Jam Terbesar");
        chkUrutJamTerbanyak.addActionListener(e -> refreshTabelKompensasi());

        filterPanel.add(new JLabel("Pencarian Real-Time:"));
        filterPanel.add(txtCari);
        filterPanel.add(new JLabel("Kategori:"));
        filterPanel.add(cmbFilterJenis);
        filterPanel.add(chkUrutJamTerbanyak);

        rightPanel.add(filterPanel, BorderLayout.NORTH);

        modelKompensasi = new DefaultTableModel(
                new String[]{"ID", "NIM", "Kategori", "Detail Pekerjaan (Polimorfik)", "Durasi", "Konversi Jam", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblKompensasi = new JTable(modelKompensasi);
        tblKompensasi.setRowHeight(26);
        tblKompensasi.getColumnModel().getColumn(0).setMaxWidth(45);
        tblKompensasi.getColumnModel().getColumn(1).setPreferredWidth(95);
        tblKompensasi.getColumnModel().getColumn(2).setPreferredWidth(85);
        tblKompensasi.getColumnModel().getColumn(3).setPreferredWidth(350);
        tblKompensasi.getSelectionModel().addListSelectionListener(e -> isiFormDariTabel());

        rightPanel.add(new JScrollPane(tblKompensasi), BorderLayout.CENTER);

        // Action Bar Bawah Tabel (Verifikasi Transaksi, Ekspor CSV, Serialisasi Backup/Restore)
        JPanel bottomActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));

        JButton btnBackupSer = new JButton("Backup (.ser)");
        btnBackupSer.addActionListener(e -> aksiBackupSerialisasi());

        JButton btnRestoreSer = new JButton("Baca Snapshot (.ser)");
        btnRestoreSer.addActionListener(e -> aksiRestoreSerialisasi());

        JButton btnExportCsv = new JButton("Ekspor Laporan CSV");
        btnExportCsv.addActionListener(e -> aksiEksporCsv());

        JButton btnVerifikasi = new JButton("Verifikasi & Kurangi Jam Kompensasi");
        btnVerifikasi.setBackground(new Color(24, 58, 109));
        btnVerifikasi.setForeground(Color.WHITE);
        btnVerifikasi.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnVerifikasi.addActionListener(e -> aksiVerifikasiKompensasi());

        bottomActionPanel.add(btnBackupSer);
        bottomActionPanel.add(btnRestoreSer);
        bottomActionPanel.add(btnExportCsv);
        bottomActionPanel.add(btnVerifikasi);
        rightPanel.add(bottomActionPanel, BorderLayout.SOUTH);

        mainPanel.add(rightPanel, BorderLayout.CENTER);
        toggleFieldJenis();
        return mainPanel;
    }

    private JPanel buildTabMaster() {
        JPanel masterPanel = new JPanel(new GridLayout(1, 2, 14, 12));
        masterPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Panel Kiri: CRUD Mahasiswa
        JPanel pnlMhs = new JPanel(new BorderLayout(8, 8));
        pnlMhs.setBorder(BorderFactory.createTitledBorder("Data Master Mahasiswa & Beban Alpha"));

        JPanel formMhs = new JPanel(new GridLayout(5, 2, 6, 6));
        txtNimMhs = new JTextField();
        txtNamaMhs = new JTextField();
        txtKelasMhs = new JTextField();
        txtAlphaMhs = new JTextField();
        JButton btnTambahMhs = new JButton("Tambah Mahasiswa");
        btnTambahMhs.addActionListener(e -> {
            try {
                int jam = Integer.parseInt(txtAlphaMhs.getText().trim());
                controller.tambahMahasiswa(txtNimMhs.getText(), txtNamaMhs.getText(), txtKelasMhs.getText(), jam);
                txtNimMhs.setText(""); txtNamaMhs.setText(""); txtKelasMhs.setText(""); txtAlphaMhs.setText("");
                muatSemuaData();
                JOptionPane.showMessageDialog(this, "Data mahasiswa berhasil ditambahkan.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Total jam alpha harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
            } catch (KompensasiException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton btnHapusMhs = new JButton("Hapus Mahasiswa Terpilih");
        btnHapusMhs.addActionListener(e -> {
            int row = tblMahasiswa.getSelectedRow();
            if (row >= 0) {
                try {
                    String nim = modelMahasiswa.getValueAt(row, 0).toString();
                    controller.hapusMahasiswa(nim);
                    muatSemuaData();
                } catch (KompensasiException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        formMhs.add(new JLabel("NIM:")); formMhs.add(txtNimMhs);
        formMhs.add(new JLabel("Nama Lengkap:")); formMhs.add(txtNamaMhs);
        formMhs.add(new JLabel("Kelas (misal TRPL-3E):")); formMhs.add(txtKelasMhs);
        formMhs.add(new JLabel("Total Jam Alpha:")); formMhs.add(txtAlphaMhs);
        formMhs.add(btnTambahMhs); formMhs.add(btnHapusMhs);

        modelMahasiswa = new DefaultTableModel(new String[]{"NIM", "Nama", "Kelas", "Jam Alpha", "Sisa Kompen"}, 0);
        tblMahasiswa = new JTable(modelMahasiswa);
        tblMahasiswa.setRowHeight(24);

        pnlMhs.add(formMhs, BorderLayout.NORTH);
        pnlMhs.add(new JScrollPane(tblMahasiswa), BorderLayout.CENTER);

        // Panel Kanan: CRUD Dosen
        JPanel pnlDosen = new JPanel(new BorderLayout(8, 8));
        pnlDosen.setBorder(BorderFactory.createTitledBorder("Data Master Dosen Penanggung Jawab"));

        JPanel formDosen = new JPanel(new GridLayout(4, 2, 6, 6));
        txtNipDosen = new JTextField();
        txtNamaDosen = new JTextField();
        txtBidangDosen = new JTextField();
        JButton btnTambahDosen = new JButton("Tambah Dosen");
        btnTambahDosen.addActionListener(e -> {
            try {
                controller.tambahDosen(txtNipDosen.getText(), txtNamaDosen.getText(), txtBidangDosen.getText());
                txtNipDosen.setText(""); txtNamaDosen.setText(""); txtBidangDosen.setText("");
                muatSemuaData();
                JOptionPane.showMessageDialog(this, "Data dosen berhasil ditambahkan.");
            } catch (KompensasiException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton btnHapusDosen = new JButton("Hapus Dosen Terpilih");
        btnHapusDosen.addActionListener(e -> {
            int row = tblDosen.getSelectedRow();
            if (row >= 0) {
                try {
                    String nip = modelDosen.getValueAt(row, 0).toString();
                    controller.hapusDosen(nip);
                    muatSemuaData();
                } catch (KompensasiException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        formDosen.add(new JLabel("NIP:")); formDosen.add(txtNipDosen);
        formDosen.add(new JLabel("Nama & Gelar:")); formDosen.add(txtNamaDosen);
        formDosen.add(new JLabel("Bidang Keahlian:")); formDosen.add(txtBidangDosen);
        formDosen.add(btnTambahDosen); formDosen.add(btnHapusDosen);

        modelDosen = new DefaultTableModel(new String[]{"NIP", "Nama Dosen", "Bidang Keahlian"}, 0);
        tblDosen = new JTable(modelDosen);
        tblDosen.setRowHeight(24);

        pnlDosen.add(formDosen, BorderLayout.NORTH);
        pnlDosen.add(new JScrollPane(tblDosen), BorderLayout.CENTER);

        masterPanel.add(pnlMhs);
        masterPanel.add(pnlDosen);
        return masterPanel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private void toggleFieldJenis() {
        boolean isAkademik = "AKADEMIK".equals(cmbJenis.getSelectedItem());
        txtMataKuliah.setEnabled(isAkademik);
        cmbDosen.setEnabled(isAkademik);
        txtLokasiLab.setEnabled(!isAkademik);
        if (isAkademik) {
            txtLokasiLab.setText("");
        } else {
            txtMataKuliah.setText("");
        }
    }

    private void mulaiThreadPemantau() {
        pemantauWorker = new PemantauTanggunganWorker(() -> daftarKompensasiSaatIni, lblPemantauThread);
        Thread threadPemantau = new Thread(pemantauWorker, "Thread-Pemantau-Kompensasi");
        threadPemantau.setDaemon(true);
        threadPemantau.start();
    }

    private void muatSemuaData() {
        try {
            List<Mahasiswa> listMhs = controller.getSemuaMahasiswa();
            cmbMahasiswa.removeAllItems();
            modelMahasiswa.setRowCount(0);
            for (Mahasiswa m : listMhs) {
                cmbMahasiswa.addItem(m);
                modelMahasiswa.addRow(new Object[]{
                        m.getNim(), m.getNama(), m.getKelas(), m.getTotalJamAlpha(), m.getSisaJamKompensasi() + " Jam"
                });
            }
            updateLabelSisaJamMahasiswa();

            List<Dosen> listDosen = controller.getSemuaDosen();
            cmbDosen.removeAllItems();
            modelDosen.setRowCount(0);
            for (Dosen d : listDosen) {
                cmbDosen.addItem(d);
                modelDosen.addRow(new Object[]{d.getNip(), d.getNamaDosen(), d.getBidangKeahlian()});
            }

            daftarKompensasiSaatIni = controller.getSemuaKompensasi();
            refreshTabelKompensasi();
        } catch (KompensasiException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Koneksi Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTabelKompensasi() {
        String keyword = txtCari.getText();
        String filter = cmbFilterJenis.getSelectedItem().toString();
        boolean urutJam = chkUrutJamTerbanyak.isSelected();

        List<PekerjaanKompensasi> hasil = controller.filterDanUrutkan(daftarKompensasiSaatIni, keyword, filter, urutJam);
        modelKompensasi.setRowCount(0);

        for (PekerjaanKompensasi p : hasil) {
            modelKompensasi.addRow(new Object[]{
                    p.getIdPekerjaan(),
                    p.getNimMahasiswa(),
                    p.getJenisLabel(),
                    p.getDeskripsiDetail(),
                    p.getDurasiJam() + " Jam",
                    p.hitungPenguranganJam() + " Jam",
                    p.isStatusSelesai() ? "Selesai" : "Belum Selesai"
            });
        }

        Map<String, Integer> rekap = controller.hitungRekapJamPerKategori(daftarKompensasiSaatIni);
        lblStatistikFooter.setText(String.format(
                "Total Tugas: %d | Potensi Pengurangan Jam — Akademik: %d Jam | Fasilitas: %d Jam",
                daftarKompensasiSaatIni.size(), rekap.get("AKADEMIK"), rekap.get("FASILITAS")
        ));
    }

    private void updateLabelSisaJamMahasiswa() {
        Mahasiswa m = (Mahasiswa) cmbMahasiswa.getSelectedItem();
        if (m != null) {
            lblInfoSisaJam.setText("Sisa Tanggungan Kompensasi: " + m.getSisaJamKompensasi() + " Jam (dari " + m.getTotalJamAlpha() + " Jam Alpha)");
        }
    }

    private void isiFormDariTabel() {
        int row = tblKompensasi.getSelectedRow();
        if (row >= 0) {
            int id = Integer.parseInt(modelKompensasi.getValueAt(row, 0).toString());
            for (PekerjaanKompensasi p : daftarKompensasiSaatIni) {
                if (p.getIdPekerjaan() == id) {
                    selectedKompensasi = p;
                    txtNamaPekerjaan.setText(p.getNamaPekerjaan());
                    txtDurasiJam.setText(String.valueOf(p.getDurasiJam()));
                    break;
                }
            }
        }
    }

    private void aksiTambahKompensasi() {
        try {
            controller.tambahKompensasi(
                    cmbJenis.getSelectedItem().toString(),
                    (Mahasiswa) cmbMahasiswa.getSelectedItem(),
                    txtNamaPekerjaan.getText(),
                    txtDurasiJam.getText(),
                    txtMataKuliah.getText(),
                    (Dosen) cmbDosen.getSelectedItem(),
                    txtLokasiLab.getText()
            );
            bersihkanFormKompensasi();
            muatSemuaData();
            JOptionPane.showMessageDialog(this, "Pekerjaan kompensasi berhasil ditambahkan!");
        } catch (KompensasiException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiUbahKompensasi() {
        if (selectedKompensasi == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris pekerjaan kompensasi pada tabel terlebih dahulu.");
            return;
        }
        try {
            controller.ubahKompensasi(selectedKompensasi, txtNamaPekerjaan.getText(), txtDurasiJam.getText());
            bersihkanFormKompensasi();
            muatSemuaData();
            JOptionPane.showMessageDialog(this, "Data pekerjaan kompensasi berhasil diperbarui.");
        } catch (KompensasiException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapusKompensasi() {
        if (selectedKompensasi == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris pekerjaan kompensasi yang akan dihapus.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus data pekerjaan terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                controller.hapusKompensasi(selectedKompensasi.getIdPekerjaan());
                bersihkanFormKompensasi();
                muatSemuaData();
            } catch (KompensasiException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void aksiVerifikasiKompensasi() {
        if (selectedKompensasi == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris pekerjaan kompensasi yang akan diverifikasi.");
            return;
        }
        String kode = JOptionPane.showInputDialog(this,
                "Masukkan Kode Otorisasi Pengesahan:\n(DOSEN-POLMED untuk Akademik | LABORAN-POLMED untuk Fasilitas)",
                "Verifikasi Kompensasi", JOptionPane.QUESTION_MESSAGE);

        if (kode != null) {
            try {
                int pengurangan = selectedKompensasi.hitungPenguranganJam();
                controller.verifikasiKompensasi(selectedKompensasi, kode);
                bersihkanFormKompensasi();
                muatSemuaData();
                JOptionPane.showMessageDialog(this,
                        "Verifikasi berhasil! Sisa jam kompensasi mahasiswa berkurang sebesar " + pengurangan + " jam.");
            } catch (KompensasiException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Verifikasi Gagal", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void aksiBackupSerialisasi() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("backup_kompensasi.ser"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                HasilOperasi<File> hasil = controller.backupSerialisasi(daftarKompensasiSaatIni, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, hasil.getPesan());
            } catch (KompensasiException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error Serialisasi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void aksiRestoreSerialisasi() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                HasilOperasi<List<PekerjaanKompensasi>> hasil = controller.restoreSerialisasi(chooser.getSelectedFile());
                StringBuilder sb = new StringBuilder(hasil.getPesan() + "\n\n");
                for (PekerjaanKompensasi p : hasil.getData()) {
                    sb.append("• ").append(p.getDeskripsiDetail()).append(" (").append(p.hitungPenguranganJam()).append(" jam)\n");
                }
                JTextArea area = new JTextArea(sb.toString(), 12, 45);
                area.setEditable(false);
                JOptionPane.showMessageDialog(this, new JScrollPane(area), "Hasil Deserialisasi Objek", JOptionPane.INFORMATION_MESSAGE);
            } catch (KompensasiException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error Deserialisasi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void aksiEksporCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Laporan_Kompensasi_Polmed.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            ExportCsvWorker worker = new ExportCsvWorker(daftarKompensasiSaatIni, file) {
                @Override
                protected void done() {
                    try {
                        File saved = get();
                        JOptionPane.showMessageDialog(MainFrame.this,
                                "Laporan CSV berhasil diekspor di latar belakang ke:\n" + saved.getAbsolutePath());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(MainFrame.this,
                                "Gagal mengekspor laporan: " + ex.getMessage(), "Error Ekspor", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void bersihkanFormKompensasi() {
        selectedKompensasi = null;
        txtNamaPekerjaan.setText("");
        txtDurasiJam.setText("");
        txtMataKuliah.setText("");
        txtLokasiLab.setText("");
        tblKompensasi.clearSelection();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
