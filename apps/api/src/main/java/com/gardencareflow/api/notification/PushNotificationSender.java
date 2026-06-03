package com.gardencareflow.api.notification;

/**
 * Abstração de envio de push. A implementação padrão apenas registra em log;
 * a integração real com Firebase Cloud Messaging (Android/iOS/Web) entra aqui.
 */
public interface PushNotificationSender {
    void send(PushMessage message);
}
