package re.jws_ss20_ex01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import re.jws_ss20_ex01.entity.Role;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}
