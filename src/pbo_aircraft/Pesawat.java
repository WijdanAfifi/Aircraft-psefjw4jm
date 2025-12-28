package pbo_aircraft;

public abstract class Pesawat {
    protected int id, kapasitas;
    protected String namaPesawat;
    protected double hargaSewa;
    protected double estimasiWaktu; // JAM

    public Pesawat(int id, String namaPesawat, int kapasitas,
                   double hargaSewa, double estimasiWaktu) {
        this.id = id;
        this.namaPesawat = namaPesawat;
        this.kapasitas = kapasitas;
        this.hargaSewa = hargaSewa;
        this.estimasiWaktu = estimasiWaktu;
    }

    public int getId() {
        return id;
    }

    public String getNamaPesawat() {
        return namaPesawat;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public double getHargaSewa() {
        return hargaSewa;
    }

    public double getEstimasiWaktu() {
        return estimasiWaktu;
    }

    // POLYMORPHISM
    public abstract double hitungBiaya(double jam);
}
