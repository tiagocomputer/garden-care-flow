package com.gardencareflow.api.notification;

import com.gardencareflow.api.notification.dto.RegisterDeviceTokenRequest;
import com.gardencareflow.api.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class DeviceTokenService {

    private final DeviceTokenRepository deviceTokenRepository;
    private final UserRepository userRepository;

    public DeviceTokenService(DeviceTokenRepository deviceTokenRepository, UserRepository userRepository) {
        this.deviceTokenRepository = deviceTokenRepository;
        this.userRepository = userRepository;
    }

    /** Registra ou atualiza (move para o usuário atual) um token de dispositivo. */
    @Transactional
    public void register(UUID userId, RegisterDeviceTokenRequest request) {
        DeviceToken token = deviceTokenRepository.findByToken(request.token())
                .orElseGet(DeviceToken::new);
        token.setUser(userRepository.getReferenceById(userId));
        token.setToken(request.token());
        token.setPlatform(request.platform());
        token.setLastSeenAt(Instant.now());
        deviceTokenRepository.save(token);
    }
}
