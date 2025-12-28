package pbo_aircraft;

public abstract class Pesawat {
    protected String namaPesawat;
    protected double hargaSewa;
    protected int id, kapasitas;
    
    public Pesawat(int id, String namaPesawat, int kapasitas, double hargaSewa) {
        this.id = id;
        this.namaPesawat = namaPesawat;
        this.kapasitas = kapasitas;
        this.hargaSewa = hargaSewa;
    }

    public int getId() {
        return id;
    }

    public String getNamaPesawat() {
        return namaPesawat;
    }

    // POLYMORPHISM
    public abstract double hitungBiaya(double jam);
}
