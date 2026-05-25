package model;

/**
 * MODEL - DetailResep
 * Merepresentasikan satu baris bahan dalam sebuah resep.
 * OOP INHERITANCE  : extends BaseModel
 * OOP ENCAPSULATION: field private, getter/setter
 */
public class DetailResep extends BaseModel {

    private int    idResep;
    private String namaBahan;
    private double jumlah;
    private String satuan;

    public DetailResep() {}

    /** Constructor untuk baris baru di JTable (belum ada id & idResep) */
    public DetailResep(String namaBahan, double jumlah, String satuan) {
        this.namaBahan = namaBahan;
        this.jumlah    = jumlah;
        this.satuan    = satuan;
    }

    /** Constructor penuh (dari SELECT) */
    public DetailResep(int id, int idResep, String namaBahan, double jumlah, String satuan) {
        super(id);
        this.idResep   = idResep;
        this.namaBahan = namaBahan;
        this.jumlah    = jumlah;
        this.satuan    = satuan;
    }

    // ---------- Getter & Setter ----------
    public int    getIdResep()            { return idResep; }
    public void   setIdResep(int v)       { this.idResep = v; }

    public String getNamaBahan()          { return namaBahan; }
    public void   setNamaBahan(String v)  { this.namaBahan = v; }

    public double getJumlah()             { return jumlah; }
    public void   setJumlah(double v)     { this.jumlah = v; }

    public String getSatuan()             { return satuan; }
    public void   setSatuan(String v)     { this.satuan = v; }

    @Override
    public String getDisplayName() { return namaBahan; }
}
