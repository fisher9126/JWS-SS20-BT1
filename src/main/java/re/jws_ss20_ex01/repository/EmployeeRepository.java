package re.jws_ss20_ex01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import re.jws_ss20_ex01.entity.Employee;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByUsername(String username);
}
