package com.ndsp.groogy.domain.port;

import com.ndsp.groogy.domain.model.UserAccount;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para consultar y registrar usuarios en el sistema (Java 8).
 */
public interface UserRepositoryPort {

    Optional<UserAccount> findByUsername(String username);

    void saveUser(UserAccount user);

    List<UserAccount> findAll();

    boolean existsByUsername(String username);
}
