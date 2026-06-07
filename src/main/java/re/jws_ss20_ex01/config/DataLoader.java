package re.jws_ss20_ex01.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import re.jws_ss20_ex01.entity.Employee;
import re.jws_ss20_ex01.entity.Role;
import re.jws_ss20_ex01.repository.EmployeeRepository;
import re.jws_ss20_ex01.repository.RoleRepository;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (roleRepository.count() > 0) return;

        Role admin = roleRepository.save(Role.builder().name("ROLE_ADMIN").build());
        Role user = roleRepository.save(Role.builder().name("ROLE_USER").build());

        employeeRepository.save(Employee.builder()
                .username("admin")
                .password(passwordEncoder.encode("123456"))
                .active(true)
                .roles(Set.of(admin, user))
                .build());

        employeeRepository.save(Employee.builder()
                .username("user1")
                .password(passwordEncoder.encode("123456"))
                .active(true)
                .roles(Set.of(user))
                .build());
    }
}
