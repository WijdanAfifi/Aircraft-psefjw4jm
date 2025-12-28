package pbo_aircraft;

import java.util.Scanner;
import pbo_aircraft.models.Customer;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("PROGRAM SEWA JET PRIBADI");

        // LOGIN
        System.out.print("\nMasukkan Passport: ");
        String passport = sc.nextLine();
        Customer customer = Menu.loginOrRegister(passport);

        if (customer == null) return;

        System.out.println("Selamat datang, " + customer.getFullName());

        // ===== MENU UTAMA =====
        int menu;
        do {
            System.out.println("\n====== MENU UTAMA ======");
            System.out.println("1. Lihat Data Pesawat");
            System.out.println("2. Booking Jet");
            System.out.println("3. Lihat Invoice");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");

            menu = sc.nextInt();
            sc.nextLine(); // WAJIB

            switch (menu) {
                case 1 -> Menu.lihatPesawat();
                case 2 -> Menu.bookingJet(customer);
                case 3 -> Menu.lihatInvoice(customer);
                case 0 -> System.out.println("Terima kasih.");
                default -> System.out.println("Menu tidak tersedia.");
            }
        } while (menu != 0);
    }
    
}