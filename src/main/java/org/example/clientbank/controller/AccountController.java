package org.example.clientbank.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.clientbank.controller.dto.RequestBodyRechargeAccount;
import org.example.clientbank.controller.dto.RequestBodyTransferMoney;
import org.example.clientbank.controller.dto.RequestBodyWithdrawalAccount;
import org.example.clientbank.facade.AccountFacade;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/accounts")
public class AccountController {
    private final AccountFacade accountFacade;

    @PostMapping("/rechargeAccount")
    public ResponseEntity<Boolean> rechargeAccount(@Valid @RequestBody RequestBodyRechargeAccount body) {
        log.info("Request to recharge account: number={}", body.getNumber());
        boolean isRecharged = accountFacade.rechargeAccount(body.getNumber(), body.getAmount());
        return isRecharged ? ResponseEntity.ok(true) : ResponseEntity.badRequest().build();
    }

    @PostMapping("/withdrawal")
    public ResponseEntity<Boolean> withdrawal(@Valid @RequestBody RequestBodyWithdrawalAccount body) {
        log.info("Request to withdraw from account: number={}", body.getNumber());
        boolean isWithdrawal = accountFacade.withdrawal(body.getNumber(), body.getAmount());
        return isWithdrawal ? ResponseEntity.ok(true) : ResponseEntity.badRequest().build();
    }

    @PostMapping("/transferMoney")
    public ResponseEntity<Void> transferMoney(@Valid @RequestBody RequestBodyTransferMoney body) {
        log.info("Request to transfer money: fromAccount={}, toAccount={}", body.getFromAccountNumber(), body.getToAccountNumber());
        boolean isTransfer = accountFacade.transferMoney(body.getFromAccountNumber(), body.getToAccountNumber(), body.getAmount());
        return isTransfer ? ResponseEntity.noContent().build() : ResponseEntity.badRequest().build();
    }
}
