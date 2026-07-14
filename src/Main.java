import java.sql.*;
import java.util.Scanner;

public class Main {

    static final String URL = "jdbc:mysql://localhost:3306/toko_retail";
    static final String USER = "root";
    static final String PASSWORD = "";

    static Connection conn;
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Berhasil terhubung ke database toko_retail!\n");
        } catch (SQLException e) {
            System.out.println("Gagal koneksi ke database: " + e.getMessage());
            return;
        }

        boolean running = true;
        while (running) {
            tampilkanMenu();
            System.out.print("Pilihan : ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    tampilSemuaData();
                    break;
                case "2":
                    tambahData();
                    break;
                case "3":
                    cariData();
                    break;
                case "4":
                    ubahData();
                    break;
                case "5":
                    hapusData();
                    break;
                case "0":
                    running = false;
                    System.out.println("Terima kasih, sampai jumpa!");
                    break;
                default:
                    System.out.println("Pilihan tidak valid!\n");
            }
        }

        try {
            conn.close();
        } catch (SQLException e) {
            
        }
    }

    static void tampilkanMenu() {
        System.out.println("========================================");
        System.out.println("           MENU TOKO RETAIL");
        System.out.println("========================================");
        System.out.println("1. Tampil Semua Data");
        System.out.println("2. Tambah Data");
        System.out.println("3. Cari Data");
        System.out.println("4. Ubah Data");
        System.out.println("5. Hapus Data");
        System.out.println("0. Keluar");
    }

    // 1. Tampil Semua Data
    static void tampilSemuaData() {
        String sql = "SELECT * FROM barang ORDER BY id";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n============ DAFTAR BARANG TOKO RETAIL ============");
            System.out.printf("%-3s %-6s %-20s %-10s %-6s%n", "#", "Kode", "Nama Barang", "Harga", "Stok");
            System.out.println("----------------------------------------------------");

            int no = 1;
            while (rs.next()) {
                System.out.printf("%-3d %-6s %-20s %-10d %-6d%n",
                        no++,
                        rs.getString("kode"),
                        rs.getString("nama_barang"),
                        rs.getInt("harga"),
                        rs.getInt("stok"));
            }
            System.out.println("Total: " + (no - 1) + " barang\n");

        } catch (SQLException e) {
            System.out.println("Terjadi error: " + e.getMessage());
        }
    }

    // 2. Tambah Data
    static void tambahData() {
        System.out.println("\n--- Tambah Data Barang ---");
        System.out.print("Kode Barang   : ");
        String kode = scanner.nextLine();
        System.out.print("Nama Barang   : ");
        String nama = scanner.nextLine();
        System.out.print("Harga         : ");
        int harga = Integer.parseInt(scanner.nextLine());
        System.out.print("Stok          : ");
        int stok = Integer.parseInt(scanner.nextLine());

        String sql = "INSERT INTO barang (kode, nama_barang, harga, stok) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setInt(3, harga);
            ps.setInt(4, stok);
            ps.executeUpdate();
            System.out.println("Data berhasil ditambahkan!\n");
        } catch (SQLException e) {
            System.out.println("Gagal menambah data: " + e.getMessage());
        }
    }

    // 3. Cari Data
    static void cariData() {
        System.out.print("\nMasukkan kode/nama barang yang dicari: ");
        String keyword = scanner.nextLine();

        String sql = "SELECT * FROM barang WHERE kode LIKE ? OR nama_barang LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            System.out.println("\n============ HASIL PENCARIAN ============");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("Kode: %s | Nama: %s | Harga: %d | Stok: %d%n",
                        rs.getString("kode"), rs.getString("nama_barang"),
                        rs.getInt("harga"), rs.getInt("stok"));
            }
            if (!found) System.out.println("Data tidak ditemukan.");
            System.out.println();

        } catch (SQLException e) {
            System.out.println("Terjadi error: " + e.getMessage());
        }
    }

    // 4. Ubah Data
    static void ubahData() {
        System.out.print("\nMasukkan kode barang yang ingin diubah: ");
        String kode = scanner.nextLine();

        String cekSql = "SELECT * FROM barang WHERE kode = ?";
        try (PreparedStatement cekPs = conn.prepareStatement(cekSql)) {
            cekPs.setString(1, kode);
            ResultSet rs = cekPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Data dengan kode tersebut tidak ditemukan.\n");
                return;
            }

            System.out.println("Data ditemukan: " + rs.getString("nama_barang")
                    + " | Harga: " + rs.getInt("harga") + " | Stok: " + rs.getInt("stok"));

            System.out.print("Nama Barang baru (kosongkan jika tidak diubah): ");
            String nama = scanner.nextLine();
            System.out.print("Harga baru (kosongkan jika tidak diubah): ");
            String hargaStr = scanner.nextLine();
            System.out.print("Stok baru (kosongkan jika tidak diubah): ");
            String stokStr = scanner.nextLine();

            String namaFinal = nama.isEmpty() ? rs.getString("nama_barang") : nama;
            int hargaFinal = hargaStr.isEmpty() ? rs.getInt("harga") : Integer.parseInt(hargaStr);
            int stokFinal = stokStr.isEmpty() ? rs.getInt("stok") : Integer.parseInt(stokStr);

            String updateSql = "UPDATE barang SET nama_barang=?, harga=?, stok=? WHERE kode=?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, namaFinal);
                ps.setInt(2, hargaFinal);
                ps.setInt(3, stokFinal);
                ps.setString(4, kode);
                ps.executeUpdate();
                System.out.println("Data berhasil diubah!\n");
            }

        } catch (SQLException e) {
            System.out.println("Terjadi error: " + e.getMessage());
        }
    }

    // 5. Hapus Data
    static void hapusData() {
        System.out.print("\nMasukkan kode barang yang ingin dihapus: ");
        String kode = scanner.nextLine();

        String sql = "DELETE FROM barang WHERE kode = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Data berhasil dihapus!\n");
            } else {
                System.out.println("Data dengan kode tersebut tidak ditemukan.\n");
            }
        } catch (SQLException e) {
            System.out.println("Terjadi error: " + e.getMessage());
        }
    }
}