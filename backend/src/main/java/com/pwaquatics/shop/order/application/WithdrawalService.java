package com.pwaquatics.shop.order.application;

import com.pwaquatics.shop.common.text.EmailNames;
import com.pwaquatics.shop.content.application.ContactService;
import com.pwaquatics.shop.notification.application.OutboxService;
import com.pwaquatics.shop.notification.domain.EmailMessage;
import com.pwaquatics.shop.order.application.view.WithdrawalReceiptView;
import com.pwaquatics.shop.order.domain.Order;
import com.pwaquatics.shop.order.infrastructure.OrderRepository;
import com.pwaquatics.shop.security.ratelimit.RateLimiter;
import com.pwaquatics.shop.shipping.application.ShippingService;
import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The online withdrawal function (Art. 11a of Directive 2011/83/EU, § 356a BGB): anyone can
 * declare the withdrawal from a contract without signing in, and gets an acknowledgement with the
 * statement and the time it arrived.
 *
 * <p>Every statement is accepted and handed to the shop, whether or not it fits an order; the owner
 * decides what follows. The answer is the same in all cases, so it does not reveal which orders
 * exist. The order itself is not changed.
 */
@Service
public class WithdrawalService {

    private static final Pattern PLAIN_ORDER_NUMBER = Pattern.compile("[A-Z0-9 -]{1,20}");

    private final OrderRepository orders;
    private final ContactService inbox;
    private final OutboxService outbox;
    private final RateLimiter rateLimiter;
    private final Clock clock;

    WithdrawalService(
            OrderRepository orders,
            ContactService inbox,
            OutboxService outbox,
            RateLimiter rateLimiter,
            Clock clock) {
        this.orders = orders;
        this.inbox = inbox;
        this.outbox = outbox;
        this.rateLimiter = rateLimiter;
        this.clock = clock;
    }

    /** @param german whether the acknowledgement is written in German */
    @Transactional
    public WithdrawalReceiptView submit(SubmitWithdrawal command, boolean german, String clientIp) {
        rateLimiter.consume("withdrawal", clientIp);
        rateLimiter.consume("withdrawal-address", command.email().toLowerCase(Locale.ROOT));
        Instant now = clock.instant();
        Order order = orders.findByOrderNumber(command.orderNumber()).orElse(null);
        boolean matches = order != null && order.getCustomerEmail().equalsIgnoreCase(command.email());
        String hint = matches
                ? "The email address is the one the order was placed with."
                : order == null
                        ? "No order has this number. Please ask the customer which order they mean."
                        : "The email address is NOT the one the order was placed with. Please check with the customer of the order before you pay anything back.";
        inbox.fileWithdrawal(command.name(), command.email(), command.orderNumber(),
                statement(command, false, now, true), hint, now);
        outbox.enqueueEmail(acknowledgement(command, german, now, matches));
        return new WithdrawalReceiptView(now);
    }

    private static EmailMessage acknowledgement(SubmitWithdrawal command, boolean german, Instant now, boolean matches) {
        String body = german
                ? """
                Hallo%s,

                wir haben deinen Widerruf erhalten. Das ist deine Eingangsbestätigung; bitte bewahre sie auf.

                %s
                Wir melden uns mit den nächsten Schritten.
                """
                : """
                Hello%s,

                we have received your withdrawal from the contract. This is your acknowledgement of receipt; please keep it.

                %s
                We will get in touch about the next steps.
                """;
        return new EmailMessage(
                command.email(),
                null,
                german ? "Eingangsbestätigung für deinen Widerruf" : "We have received your withdrawal",
                body.formatted(EmailNames.afterGreeting(command.name()), statement(command, german, now, matches)));
    }

    /**
     * The statement as it was sent, with the time it arrived.
     *
     * @param trusted false for the acknowledgement when the address does not belong to the order:
     *     it may be a stranger's, so text that could carry an advert or a link is not repeated
     */
    private static String statement(SubmitWithdrawal command, boolean german, Instant now, boolean trusted) {
        String notRepeated = german ? "(wie von dir eingegeben)" : "(as you entered it)";
        String name = trusted || EmailNames.safe(command.name()) != null ? command.name() : notRepeated;
        String number = trusted || PLAIN_ORDER_NUMBER.matcher(command.orderNumber()).matches()
                ? command.orderNumber()
                : notRepeated;
        StringBuilder text = new StringBuilder();
        text.append(german ? "Hiermit widerrufe ich den Vertrag über diese Bestellung.\n" : "I hereby withdraw from the contract for this order.\n");
        text.append("Name: ").append(name).append('\n');
        text.append(german ? "Bestellnummer: " : "Order number: ").append(number).append('\n');
        text.append(german ? "E-Mail: " : "Email: ").append(command.email()).append('\n');
        if (command.items() != null) {
            text.append(german ? "Nur für diese Artikel: " : "Only for these items: ")
                    .append(trusted ? command.items() : notRepeated).append('\n');
        }
        text.append(german ? "Eingegangen am: " : "Received: ")
                .append(DateTimeFormatter.ofPattern(german ? "d. MMMM yyyy, HH:mm:ss" : "d MMMM yyyy, HH:mm:ss",
                                german ? Locale.GERMAN : Locale.ENGLISH)
                        .withZone(ShippingService.SHOP_ZONE)
                        .format(now))
                .append(german ? " Uhr (deutsche Zeit)\n" : " (German time)\n");
        return text.toString();
    }
}
