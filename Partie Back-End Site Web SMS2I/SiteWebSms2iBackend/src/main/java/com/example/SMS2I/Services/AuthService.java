package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.JwtUtil;
import com.example.SMS2I.Entity.User;
import com.example.SMS2I.Entity.authrequest;
import com.example.SMS2I.Entity.authresponse;
import com.example.SMS2I.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final JavaMailSenderImpl mailSender;


    public PasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }



    public authresponse authenticate(authrequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Mot de passe incorrect");
        }
        String token = jwtUtil.generateToken(user.getEmail());

        return new authresponse(
                token,
                user.getId(),
                user.getRole(),
                user.getNom(),
                user.getPrenom(),
                user.getEmail()
        );
    }





}
