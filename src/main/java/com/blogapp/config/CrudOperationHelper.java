package com.blogapp.config;

import com.blogapp.model.User;
import com.blogapp.repository.UserRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class CrudOperationHelper {

    public <E, ID> E saveEntity(JpaRepository<E, ID> repository, E entity) {
        return repository.save(entity);
    }

    public <E, ID> List<E> findAllEntities(JpaRepository<E, ID> repository) {
        return repository.findAll();
    }

    public <E, ID> Optional<E> findById(JpaRepository<E, ID> repository, ID id) {
        return repository.findById(id);
    }

    public Optional<User> findByUsername(UserRepository repository, String username) {
        return repository.findByUsername(username);
    }

    public <E, ID> void deleteEntity(JpaRepository<E, ID> repository, ID id) {
        repository.deleteById(id);
    }
}