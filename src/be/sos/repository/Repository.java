package be.sos.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T, ID> {
    List<T> findAll();
    Optional<T> findById(ID id);
    List<T> findByIds(List<ID> lstIds);
    T add(T elt);
    T addWithId(T elt);
    T update(T elt);
    void delete(ID id);
    void clearAll();
    int getSize();
    String getHeaderFile();
}