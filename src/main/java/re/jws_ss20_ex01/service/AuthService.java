package re.jws_ss20_ex01.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import re.jws_ss20_ex01.dto.AuthResponse;
import re.jws_ss20_ex01.dto.LoginRequest;
import re.jws_ss20_ex01.dto.RefreshTokenRequest;
import re.jws_ss20_ex01.entity.Employee;
import re.jws_ss20_ex01.entity.Token;
import re.jws_ss20_ex01.entity.TokenType;
import re.jws_ss20_ex01.repository.EmployeeRepository;
import re.jws_ss20_ex01.repository.TokenRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        Employee employee = employeeRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        String accessToken = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);

        saveToken(employee, accessToken, TokenType.ACCESS);
        saveToken(employee, refreshToken, TokenType.REFRESH);

        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        String username = jwtService.extractUsername(refreshToken);

        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Token storedToken = tokenRepository.findByTokenValue(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (storedToken.isRevoked() || storedToken.isExpired()) {
            throw new RuntimeException("Refresh token has been revoked");
        }

        if (jwtService.isTokenExpired(refreshToken)) {
            throw new RuntimeException("Refresh token has expired");
        }

        String newAccessToken = jwtService.generateAccessToken(employee);
        saveToken(employee, newAccessToken, TokenType.ACCESS);

        return new AuthResponse(newAccessToken, refreshToken);
    }

    public void logout(String username) {
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        List<Token> validTokens = tokenRepository.findAllValidTokensByEmployee(employee.getId());

        validTokens.stream().forEach(token -> {
            token.setRevoked(true);
            token.setExpired(true);
        });

        tokenRepository.saveAll(validTokens);
        SecurityContextHolder.clearContext();
    }

    private void saveToken(Employee employee, String tokenValue, TokenType type) {
        Token token = Token.builder()
                .tokenValue(tokenValue)
                .tokenType(type)
                .revoked(false)
                .expired(false)
                .employee(employee)
                .build();
        tokenRepository.save(token);
    }
}
