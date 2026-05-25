package model;

/**
 * MODEL - Kategori
 * OOP INHERITANCE  : extends BaseModel
 * OOP ENCAPSULATION: field private
 * OOP POLYMORPHISM : override getDisplayName()
 */
public class Kategori extends BaseModel {

    private String namaKategori;

    public Kategori() {}

    public Kategori(int id, String namaKategori) {
        super(id);
        this.namaKategori = namaKategori;
    }

    public Kategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public String getNamaKategori()              { return namaKategori; }
    public void   setNamaKategori(String nama)   { this.namaKategori = nama; }

    @Override
    public String getDisplayName() { return namaKategori; }
}
