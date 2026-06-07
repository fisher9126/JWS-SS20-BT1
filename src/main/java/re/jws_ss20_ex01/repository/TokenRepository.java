package re.jws_ss20_ex01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import re.jws_ss20_ex01.entity.Token;
import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByTokenValue(String tokenValue);

    @Query("SELECT t FROM Token t WHERE t.employee.id = :employeeId AND t.revoked = false AND t.expired = false")
    List<Token> findAllValidTokensByEmployee(@Param("employeeId") Long employeeId);
}
