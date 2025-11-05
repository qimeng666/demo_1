package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


public interface UserService extends UserDetailsService {

    User create(User user);
    Optional<User> getById(Long id);
    Optional<User> update(User user);
    Optional<User> findByEmail(String email);

    Optional<User> findByName(String username);

    Long findIdByName(String username);

    UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException;
    String login(String username, String password);
}