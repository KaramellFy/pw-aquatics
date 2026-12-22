package com.pwaquatics.shop.order.api;

import com.pwaquatics.shop.order.application.SubmitWithdrawal;
import com.pwaquatics.shop.order.application.WithdrawalService;
import com.pwaquatics.shop.order.application.view.WithdrawalReceiptView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The online withdrawal function (docs/API.md §2.8); works without signing in. */
@RestController
@Tag(name = "Orders")
class WithdrawalController {

    private final WithdrawalService withdrawals;

    WithdrawalController(WithdrawalService withdrawals) {
        this.withdrawals = withdrawals;
    }

    @Operation(summary = "Withdraw from a contract; always accepted, an acknowledgement email follows")
    @PostMapping("/api/v1/withdrawals")
    @ResponseStatus(HttpStatus.ACCEPTED)
    WithdrawalReceiptView submit(@Valid @RequestBody WithdrawalRequest request, HttpServletRequest http, Locale locale) {
        String items = request.items() == null || request.items().isBlank() ? null : request.items().strip();
        return withdrawals.submit(
                new SubmitWithdrawal(
                        request.name().strip(),
                        request.email().strip(),
                        request.orderNumber().strip().toUpperCase(Locale.ROOT),
                        items),
                "de".equals(locale.getLanguage()),
                http.getRemoteAddr());
    }
}
