package com.kajasa.auth.service.impl;

import com.kajasa.auth.service.EmailCodeService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailCodeServiceImpl implements EmailCodeService {

    @Override
    public void sendVerificationCode(UUID userId) {

    }

    @Override
    public void verifyEmailCode(UUID userId, String code) {

    }
}
