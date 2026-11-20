package com.urmotors.api.auth.service;

import com.urmotors.api.auth.repository.UserAccountRepository;
import com.urmotors.api.auth.security.PasswordConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserAccountService {
    private final UserAccountRepository userAccountRepository;
    private final PasswordConfig passwordConfig;


}
