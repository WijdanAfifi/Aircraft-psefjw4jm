package pbo_aircraft;

public class LightJet extends Pesawat {
    public LightJet(int id, String namaPesawat, int kapasitas,
                    double hargaSewa, double estimasiWaktu) {
        super(id, namaPesawat, kapasitas, hargaSewa, estimasiWaktu);
    }

    @Override
    public double hitungBiaya(double jam) {
        return hargaSewa * jam;
    }
}
