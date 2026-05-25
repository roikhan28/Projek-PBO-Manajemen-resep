package dao;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO - BaseDAO (Interface)
 * OOP ABSTRACTION : Interface mendefinisikan kontrak CRUD.
 * OOP POLYMORPHISM: Setiap DAO konkret mengimplementasikan sendiri.
 */
public interface BaseDAO<T> {
    void   insert(T obj)     throws SQLException;
    List<T> findAll()        throws SQLException;
    T      findById(int id)  throws SQLException;
    void   update(T obj)     throws SQLException;
    void   delete(int id)    throws SQLException;
}
