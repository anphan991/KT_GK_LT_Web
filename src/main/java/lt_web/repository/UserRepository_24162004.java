package lt_web.repository;

import lt_web.entity.User_24162004;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository_24162004 extends JpaRepository<User_24162004, Integer> {

    Optional<User_24162004> findByUsernameIgnoreCase(String username);

    Optional<User_24162004> findByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    long countByActiveTrue();

    long countByRoleIgnoreCase(String role);

    @Query("SELECT u FROM User_24162004 u "
            + "WHERE (:role IS NULL OR UPPER(u.role) = UPPER(:role)) "
            + "AND (:kw IS NULL OR LOWER(u.username) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(u.fullname) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(u.email) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(COALESCE(u.phone, '')) LIKE LOWER(CONCAT('%', :kw, '%'))) "
            + "ORDER BY u.userId ASC")
    Page<User_24162004> searchAdminUsers(@Param("kw") String keyword,
                                         @Param("role") String role,
                                         Pageable pageable);
}
