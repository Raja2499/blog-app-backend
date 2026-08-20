package com.blogapp.service;

import com.blogapp.config.CrudOperationHelper;
import com.blogapp.dto.ApiResponse;
import com.blogapp.enums.Role;
import com.blogapp.exception.CustomException;
import com.blogapp.model.BaseEntity;
import com.blogapp.model.User;
import lombok.Getter;
import lombok.Setter;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class BaseService {

    @Autowired
    protected ModelMapper modelMapper;

    @Autowired
    protected CrudOperationHelper crudHelper;

    @Autowired
    @Qualifier("patchMapper")
    private ModelMapper patchMapper;

    // ThreadLocal ensures data is specific to the current request thread
    private static final ThreadLocal<User> authenticatedUser = new ThreadLocal<>();
    private static final ThreadLocal<Role> authenticatedRole = new ThreadLocal<>();

    @Getter
    @Setter
    private static String errorMessage = null;

    @Getter
    @Setter
    private static int statusCode = 200;

    @Getter
    @Setter
    private static String status = "Success";

    // Setters called during the Authentication/JWT filter phase
    public void setAuthenticatedUser(User user) {
        authenticatedUser.set(user);
    }

    public void setAuthenticatedRole(Role role) {
        authenticatedRole.set(role);
    }

    // Getters accessible by any service extending BaseService
    public User getAuthenticatedUser() {
        return authenticatedUser.get();
    }

    public Role getAuthenticatedRole() {
        return authenticatedRole.get();
    }

    // Method to clear context after request completion (prevents memory leaks)
    public void clear() {
        authenticatedUser.remove();
        authenticatedRole.remove();
    }

    public <E extends BaseEntity, D> ApiResponse<List> createEntity(JpaRepository<E, Long> repository, E entity, Class<D> dtoClass) {
        preInsert(entity);
        E savedEntity = crudHelper.saveEntity(repository, entity);
        D dto =modelMapper.map(savedEntity, dtoClass);

        return buildApiResponse(Collections.singletonList(dto));
    }

    public <E extends BaseEntity, D> ApiResponse<List> getEntityList(JpaRepository<E, Long> repository, Class<D> dtoClass) {
         return buildApiResponse(crudHelper.findAllEntities(repository).stream()
                .map(entity -> modelMapper.map(entity, dtoClass))
                .collect(Collectors.toList()));
    }

    public <E extends BaseEntity, D> ApiResponse<List> updateEntity(JpaRepository<E, Long> repository, Long id, Object updatedDto, Class<D> dtoClass) {
        E entity = crudHelper.findById(repository, id).orElseThrow(() -> new CustomException("ERR01",HttpStatus.NOT_FOUND));

        verifyAccessControl(entity);
        preUpdate(entity);
        patchMapper.map(updatedDto, entity);
        E savedEntity = crudHelper.saveEntity(repository, entity);
        return buildApiResponse(Collections.singletonList(modelMapper.map(savedEntity, dtoClass)));
    }

    public <E extends BaseEntity, D> ApiResponse<List> deleteEntity(JpaRepository<E, Long> repository, Long id, String entityName) {
        E entity = crudHelper.findById(repository, id).orElseThrow(() -> new CustomException("ERR01", HttpStatus.NOT_FOUND, entityName));
        verifyAccessControl(entity);
        crudHelper.deleteEntity(repository, id);
        return buildApiResponse(null);
    }

    private void preUpdate(BaseEntity entity) {
        entity.setLastUpdatedAt(LocalDateTime.now());
        entity.setLastUpdatedBy(getAuthenticatedUser().getUsername());
    }

    private void preInsert(BaseEntity entity) {
        entity.setCreatedAt(LocalDateTime.now());
        if(getAuthenticatedUser() == null || getAuthenticatedUser().getUsername() == null) {
            entity.setCreatedBy("System");
        }else{
            entity.setCreatedBy(getAuthenticatedUser().getUsername());
        }
        entity.setLastUpdatedAt(LocalDateTime.now());
        if(getAuthenticatedUser() == null || getAuthenticatedUser().getUsername() == null) {
            entity.setLastUpdatedBy("System");
        }else {
            entity.setLastUpdatedBy(getAuthenticatedUser().getUsername());
        }
    }

    /**
     * Centralized security enforcement engine.
     * Uses reflection to check ownership dynamically, allowing it to work
     * across any entity that has a getUser() method.
     */
    protected <E extends BaseEntity> void verifyAccessControl(E entity) {

        boolean isAdmin = Role.Admin.equals(getAuthenticatedRole());
        boolean isOwner = entity.getCreatedBy() != null && entity.getCreatedBy().equals(getAuthenticatedUser().getUsername());

        if (!isAdmin && !isOwner) {
            new CustomException("ER001", HttpStatus.NOT_FOUND, entity);
        }
    }


    protected <T> ApiResponse<T> buildApiResponse(T output) {

        return ApiResponse.<T>builder()
                .status(getStatus())
                .statusCode(getStatusCode())
                .output(output)
                .errorMessage(getErrorMessage())
                .build();
    }
}