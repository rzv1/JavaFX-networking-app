package persistence;

import model.Entity;

import java.util.List;

public interface IRepo<T extends Entity<ID>, ID> {
    List<T> findAll();
    T findOne(ID id);
}
