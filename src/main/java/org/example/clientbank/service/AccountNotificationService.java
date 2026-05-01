package org.example.clientbank.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.clientbank.dto.response.AccountNotificationResponse;
import org.example.clientbank.model.Account;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountNotificationService {
    private final SimpMessagingTemplate messagingTemplate;

    public void notifyAccountChanged(Account account, String operation) {
        Long customerId = account.getCustomer() == null ? null : account.getCustomer().getId();
        AccountNotificationResponse message = new AccountNotificationResponse(
                account.getId(),
                account.getNumber(),
                account.getBalance(),
                account.getCurrency(),
                customerId,
                operation
        );
        log.info("Sending websocket account update: accountId={}, operation={}", account.getId(), operation);
        messagingTemplate.convertAndSend("/topic/accounts", message);
    }
}
