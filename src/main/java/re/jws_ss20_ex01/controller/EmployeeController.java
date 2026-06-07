package re.jws_ss20_ex01.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import re.jws_ss20_ex01.repository.EmployeeRepository;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        List<EmployeeResponse> employees = employeeRepository.findAll().stream()
                .map(emp -> new EmployeeResponse(
                        emp.getId(),
                        emp.getUsername(),
                        emp.isActive(),
                        emp.getRoles().stream()
                                .map(role -> role.getName())
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(employees);
    }

    record EmployeeResponse(Long id, String username, boolean active, List<String> roles) {}
}
