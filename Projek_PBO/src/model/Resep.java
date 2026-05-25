package model;

/**
 * MODEL - Resep
 * OOP INHERITANCE  : extends BaseModel
 * OOP ENCAPSULATION: semua field private
 * OOP POLYMORPHISM : override getDisplayName()
 */
public class Resep extends BaseModel {

    private String namaResep;
    private int    porsi;
    private int    idKategori;
    private String namaKategori;   // dari JOIN, tidak disimpan ke tabel resep

    public Resep() {}

    /** Constructor untuk INSERT (tanpa id) */
    public Resep(String namaResep, int porsi, int idKategori) {
        this.namaResep   = namaResep;
        this.porsi       = porsi;
        this.idKategori  = idKategori;
    }

    /** Constructor penuh (dari SELECT) */
    public Resep(int id, String namaResep, int porsi, int idKategori, String namaKategori) {
        super(id);
        this.namaResep     = namaResep;
        this.porsi         = porsi;
        this.idKategori    = idKategori;
        this.namaKategori  = namaKategori;
    }

    // ---------- Getter & Setter (Encapsulation) ----------
    public String getNamaResep()               { return namaResep; }
    public void   setNamaResep(String v)       { this.namaResep = v; }

    public int    getPorsi()                   { return porsi; }
    public void   setPorsi(int v)              { this.porsi = v; }

    public int    getIdKategori()              { return idKategori; }
    public void   setIdKategori(int v)         { this.idKategori = v; }

    public String getNamaKategori()            { return namaKategori; }
    public void   setNamaKategori(String v)    { this.namaKategori = v; }

    @Override
    public String getDisplayName() { return namaResep; }
}
