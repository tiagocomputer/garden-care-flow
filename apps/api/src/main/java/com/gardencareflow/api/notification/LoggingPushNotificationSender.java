package com.gardencareflow.api.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação padrão: resolve os tokens do usuário e registra em log.
 * Substitua por uma integração FCM real (firebase-admin) mantendo este contrato.
 */
@Component
public class LoggingPushNotificationSender implements PushNotificationSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingPushNotificationSender.class);

    private final DeviceTokenRepository deviceTokenRepository;

    public LoggingPushNotificationSender(DeviceTokenRepository deviceTokenRepository) {
        this.deviceTokenRepository = deviceTokenRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public void send(PushMessage message) {
        List<DeviceToken> tokens = deviceTokenRepository.findByUserId(message.userId());
        log.info("[PUSH] user={} title='{}' body='{}' -> {} dispositivo(s)",
                message.userId(), message.title(), message.body(), tokens.size());
        // TODO: chamar FirebaseMessaging.getInstance().sendEachForMulticast(...) com os tokens.
    }
}
