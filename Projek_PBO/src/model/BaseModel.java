package model;

/**
 * MODEL - BaseModel (Abstract)
 * OOP ABSTRACTION  : Kelas abstrak, tidak bisa di-new langsung.
 * OOP ENCAPSULATION: Field id private, akses via getter/setter.
 */
public abstract class BaseModel {

    private int id;

    public BaseModel() {}
    public BaseModel(int id) { this.id = id; }

    public int getId()       { return id; }
    public void setId(int id){ this.id = id; }

    /** OOP ABSTRACTION: subclass WAJIB mengimplementasikan ini. */
    public abstract String getDisplayName();

    /** OOP POLYMORPHISM: toString() akan berbeda di tiap subclass. */
    @Override
    public String toString() { return getDisplayName(); }
}
