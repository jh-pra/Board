package com.example.board.service;

import com.example.board.domain.User;
import com.example.board.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.Optional;

@Service
public class FindService {

    private final UserRepository userRepository;
    public FindService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    }

