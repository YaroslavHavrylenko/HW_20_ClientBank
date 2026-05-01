package org.example.clientbank.controller;

import org.example.clientbank.controller.dto.RequestBodyRechargeAccount;
import org.example.clientbank.controller.dto.RequestBodyTransferMoney;
import org.example.clientbank.controller.dto.RequestBodyWithdrawalAccount;
import org.example.clientbank.facade.AccountFacade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {
    @Mock AccountFacade accountFacade;
    @InjectMocks AccountController accountController;

    @Test void rechargeAccountReturnsOk() {
        RequestBodyRechargeAccount body = new RequestBodyRechargeAccount();
        body.setNumber("UA1");
        body.setAmount(100.0);
        when(accountFacade.rechargeAccount("UA1", 100.0)).thenReturn(true);
        assertEquals(HttpStatus.OK, accountController.rechargeAccount(body).getStatusCode());
    }

    @Test void rechargeAccountReturnsBadRequest() {
        RequestBodyRechargeAccount body = new RequestBodyRechargeAccount();
        body.setNumber("UA1");
        body.setAmount(100.0);
        when(accountFacade.rechargeAccount("UA1", 100.0)).thenReturn(false);
        assertEquals(HttpStatus.BAD_REQUEST, accountController.rechargeAccount(body).getStatusCode());
    }

    @Test void withdrawalReturnsOk() {
        RequestBodyWithdrawalAccount body = new RequestBodyWithdrawalAccount();
        body.setNumber("UA1");
        body.setAmount(50.0);
        when(accountFacade.withdrawal("UA1", 50.0)).thenReturn(true);
        assertEquals(HttpStatus.OK, accountController.withdrawal(body).getStatusCode());
    }

    @Test void withdrawalReturnsBadRequest() {
        RequestBodyWithdrawalAccount body = new RequestBodyWithdrawalAccount();
        body.setNumber("UA1");
        body.setAmount(50.0);
        when(accountFacade.withdrawal("UA1", 50.0)).thenReturn(false);
        assertEquals(HttpStatus.BAD_REQUEST, accountController.withdrawal(body).getStatusCode());
    }

    @Test void transferMoneyReturnsNoContent() throws Exception {
        RequestBodyTransferMoney body = transferBody("UA1", "US1", 25.0);
        when(accountFacade.transferMoney("UA1", "US1", 25.0)).thenReturn(true);
        assertEquals(HttpStatus.NO_CONTENT, accountController.transferMoney(body).getStatusCode());
    }

    @Test void transferMoneyReturnsBadRequest() throws Exception {
        RequestBodyTransferMoney body = transferBody("UA1", "US1", 25.0);
        when(accountFacade.transferMoney("UA1", "US1", 25.0)).thenReturn(false);
        assertEquals(HttpStatus.BAD_REQUEST, accountController.transferMoney(body).getStatusCode());
    }

    private RequestBodyTransferMoney transferBody(String from, String to, double amount) throws Exception {
        RequestBodyTransferMoney body = new RequestBodyTransferMoney();
        setField(body, "fromAccountNumber", from);
        setField(body, "toAccountNumber", to);
        setField(body, "amount", amount);
        return body;
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
