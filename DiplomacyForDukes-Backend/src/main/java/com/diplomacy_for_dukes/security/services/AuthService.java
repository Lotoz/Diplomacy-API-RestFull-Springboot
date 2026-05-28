package com.diplomacy_for_dukes.security.services;

import com.diplomacy_for_dukes.dto.entetiesdto.UserDto;
import com.diplomacy_for_dukes.enteties.auth.User;
import com.diplomacy_for_dukes.exception.AuthException;
import com.diplomacy_for_dukes.mapper.UserMapper;
import com.diplomacy_for_dukes.repository.UserRepository;
import com.diplomacy_for_dukes.security.dto.LoginDto;
import com.diplomacy_for_dukes.security.dto.RegisterDto;
import com.diplomacy_for_dukes.security.jwt.utils.JwtGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtGenerator jwtGenerator;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;


    public String generateToken(LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return jwtGenerator.generateToken(authentication);
    }

    public UserDto registerUser(RegisterDto registerDto) {
        if(userRepository.existsByUsername(registerDto.getUsername())){
           throw new AuthException("This username is already in use");
        }
        if(userRepository.existsByEmail(registerDto.getEmail())){
            throw new AuthException("This email is already in use");
        }
        User user = userMapper.registerDtoToUser(registerDto);
        user.setPassword(passwordEncoder.encode(registerDto.getPassword()));
        userRepository.save(user);

        return userMapper.toDto(user);
    }
}
