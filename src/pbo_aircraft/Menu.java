package pbo_aircraft;

import java.sql.*;
import static pbo_aircraft.Main.sc;
import pbo_aircraft.models.Customer;

public class Menu {
    
    static Customer loginOrRegister(String passport) {
        try {
            Connection conn = Koneksi.getKoneksi();
            // CEK CUSTOMER
            String cek = "SELECT * FROM customers WHERE passport_no = ?";
            PreparedStatement ps = conn.prepareStatement(cek);
            ps.setString(1, passport);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // SUDAH ADA → LOGIN
                System.out.println("Customer ditemukan.");
                return new Customer(
                        rs.getString("id"),
                        rs.getString("full_name"),
                        rs.getString("passport_no")
                );
            } else {
                // BELUM ADA → REGISTER
                System.out.print("Nama Lengkap: ");
                String nama = sc.nextLine();

                String id = "C" + (int)(Math.random() * 1000);

                String insert = "INSERT INTO customers VALUES (?,?,?)";
                ps = conn.prepareStatement(insert);
                ps.setString(1, id);
                ps.setString(2, nama);
                ps.setString(3, passport);
                ps.executeUpdate();

                System.out.println("Registrasi berhasil.");

                return new Customer(id, nama, passport);
            }

        } catch (Exception e) {
            System.out.println("Error login: " + e.getMessage());
        }
        return null;
    }
    
    static void lihatPesawat() {
        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "SELECT * FROM pesawat";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            System.out.println("=================================================================================================================================");
            System.out.printf("%-6s %-30s %-15s %-10s %-15s%n",
                "ID", "Nama Pesawat", "Kategori", "Kapasitas",  "Harga"
            );
            System.out.println("=================================================================================================================================");
            
            while (rs.next()) {
                System.out.printf(
                    "%-6d %-30s %-15s  %-10d  Rp %,13.0f%n",
                    rs.getInt("id"), rs.getString("nama_pesawat"), rs.getString("kategori"), 
                    rs.getInt("kapasitas"), rs.getDouble("harga_sewa")
                );
            }

        } catch (Exception e) {
            System.out.println("Gagal mengambil data pesawat: " + e.getMessage());
        }
    }
    
    static void bookingJet(Customer customer) {
    try {
        Connection conn = Koneksi.getKoneksi();

        // 1. INPUT KAPASITAS
        System.out.print("Jumlah penumpang: ");
        int pax = sc.nextInt();
        sc.nextLine();

        // 2. INPUT TUJUAN
        System.out.print("Kode ICAO tujuan: ");
        String destIcao = sc.nextLine().toUpperCase();

        // 3. TAMPILKAN REKOMENDASI
        String listSql = """
            SELECT id, kategori, nama_pesawat, kode_registrasi,
                   kapasitas, harga_sewa, estimasi_waktu
            FROM pesawat
            WHERE kapasitas >= ?
            ORDER BY kapasitas
        """;

        System.out.println("\n=== Rekomendasi Pesawat ===");

        try (PreparedStatement ps = conn.prepareStatement(listSql)) {
            ps.setInt(1, pax);
            ResultSet rs = ps.executeQuery();

            boolean ada = false;
            while (rs.next()) {
                ada = true;
                System.out.println(
                    rs.getString("kode_registrasi") + " | " +
                    rs.getString("nama_pesawat") + " | " +
                    rs.getInt("kapasitas") + " Pax | " +
                    rs.getDouble("estimasi_waktu") + " Jam"
                );
            }

            if (!ada) {
                System.out.println("Tidak ada pesawat yang sesuai.");
                return;
            }
        }

        // 4. PILIH PESAWAT
        System.out.print("\nPilih kode registrasi pesawat: ");
        String kodeReg = sc.nextLine().toUpperCase();

        String detailSql = "SELECT * FROM pesawat WHERE kode_registrasi = ?";

        Pesawat pesawat;
        String kategori;

        try (PreparedStatement ps = conn.prepareStatement(detailSql)) {
            ps.setString(1, kodeReg);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.out.println("Pesawat tidak ditemukan.");
                return;
            }

            kategori = rs.getString("kategori");

            switch (kategori.toLowerCase()) {
                case "light jet" ->
                    pesawat = new LightJet(
                        rs.getInt("id"),
                        rs.getString("nama_pesawat"),
                        rs.getInt("kapasitas"),
                        rs.getDouble("harga_sewa"),
                        rs.getDouble("estimasi_waktu")
                    );
                case "mid-size jet" ->
                    pesawat = new MidJet(
                        rs.getInt("id"),
                        rs.getString("nama_pesawat"),
                        rs.getInt("kapasitas"),
                        rs.getDouble("harga_sewa"),
                        rs.getDouble("estimasi_waktu")
                    );
                case "heavy jet" ->
                    pesawat = new HeavyJet(
                        rs.getInt("id"),
                        rs.getString("nama_pesawat"),
                        rs.getInt("kapasitas"),
                        rs.getDouble("harga_sewa"),
                        rs.getDouble("estimasi_waktu")
                    );
                default -> throw new SQLException("Kategori tidak dikenal");
            }
        }

        // 5. HITUNG BIAYA OTOMATIS
        double jam = pesawat.getEstimasiWaktu();
        double total = pesawat.hitungBiaya(jam);

        // 6. SIMPAN INVOICE
        String originIcao = "WIHH"; // Halim

        String insert = """
            INSERT INTO invoices
            (id_customers, id_pesawat, origin_icao, dest_icao, total_cost)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (PreparedStatement ps = conn.prepareStatement(insert)) {
            ps.setString(1, customer.getId());
            ps.setInt(2, pesawat.getId());
            ps.setString(3, originIcao);
            ps.setString(4, destIcao);
            ps.setDouble(5, total);
            ps.executeUpdate();
        }

        // 7. OUTPUT
        System.out.println("\n=== BOOKING BERHASIL ===");
        System.out.println("Pesawat        : " + pesawat.getNamaPesawat());
        System.out.println("Durasi         : " + jam + " Jam");
        System.out.println("Total Biaya    : Rp " + total);

    } catch (SQLException e) {
        System.out.println("Error booking: " + e.getMessage());
    }
}

    
    static void lihatInvoice(Customer customer) {
        Connection conn = Koneksi.getKoneksi();
        String sql = """
            SELECT i.id, c.full_name, p.nama_pesawat, i.origin_icao, i.dest_icao, i.departure_time, i.arrival_time, i.total_cost
            FROM invoices i
            JOIN customers c ON i.id_customers = c.id
            JOIN pesawat p ON i.id_pesawat = p.id
            WHERE i.id_customers = ?
            ORDER BY i.departure_time DESC
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getId());
            ResultSet rs = ps.executeQuery();

            System.out.println("\n============================================ DATA INVOICE ====================================================");
            System.out.printf(
                "%-5s %-20s %-20s %-5s %-5s %-20s %-20s %-15s%n",
                "ID", "Customer", "Pesawat", "From", "To",
                "Departure", "Arrival", "Total"
            );
            System.out.println("=================================================================================================================");

            boolean ada = false;

            while (rs.next()) {
                ada = true;
                System.out.printf(
                    "%-5d %-20s %-20s %-5s %-5s %-20s %-20s Rp %,12.0f%n",
                    rs.getInt("id"), rs.getString("full_name"), rs.getString("nama_pesawat"),
                    rs.getString("origin_icao"), rs.getString("dest_icao"), rs.getTimestamp("departure_time"),
                    rs.getTimestamp("arrival_time"), rs.getDouble("total_cost")
                );
            }

            if (!ada) {
                System.out.println("Belum ada invoice untuk customer ini.");
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil invoice: " + e.getMessage());
        }
    }
}