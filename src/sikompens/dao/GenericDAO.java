/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sikompens.dao;

/**
 *
 * @author HERNAWATI
 */
import sikompens.exception.DatabaseException;
import java.util.List;
public interface GenericDAO<T, ID> {
    void insert(T entity) throws DatabaseException;
    void update(T entity) throws DatabaseException;
    void delete(ID id) throws DatabaseException;
    List<T> findAll() throws DatabaseException;
}
