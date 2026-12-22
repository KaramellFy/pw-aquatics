package com.pwaquatics.shop.common.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Application settings ({@code app.*}). Secrets come from environment variables only. */
@Validated
@ConfigurationProperties("app")
public record AppProperties(
        @NotBlank String baseUrl,
        @Valid @NotNull Cookies cookies,
        @Valid @NotNull Mail mail,
        @Valid @NotNull Outbox outbox,
        @Valid @NotNull Media media,
        @Valid @NotNull Security security,
        @Valid @NotNull Shipping shipping,
        @Valid @NotNull Orders orders,
        @Valid @NotNull Operator operator,
        @Valid @NotNull Legal legal,
        @Valid @NotNull BankTransfer bankTransfer,
        @Valid @NotNull Stripe stripe,
        @Valid @NotNull PayPal paypal,
        @Valid @NotNull Google google,
        @Valid @NotNull Retention retention,
        AdminBootstrap adminBootstrap,
        Map<String, @Valid RateLimit> rateLimits) {

    /** Cookie flags; {@code secure} must be true in production (HTTPS). */
    public record Cookies(boolean secure) {}

    /** Sender address and the shop inbox that receives contact messages. */
    public record Mail(@NotBlank String from, @NotBlank String shopInbox) {}

    /** Transactional outbox worker settings. */
    public record Outbox(
            boolean schedulerEnabled, @NotNull Duration pollInterval, @Min(1) int batchSize, @Min(1) int maxAttempts) {}

    /** Media storage: local directory served under {@code publicPath}. */
    public record Media(@NotBlank String localPath, @NotBlank String publicPath) {}

    /**
     * Login protection and lifetimes of emailed one-time links.
     *
     * @param adminSessionTimeout idle time after which an administrator is signed out (customers:
     *     {@code spring.session.timeout})
     */
    public record Security(
            @Min(1) int maxFailedLogins,
            @NotNull Duration lockDuration,
            @NotNull Duration verificationTokenTtl,
            @NotNull Duration passwordResetTokenTtl,
            @NotNull Duration adminSessionTimeout) {}

    /**
     * @param handlingDays days needed before a parcel can leave (0 = orders can ship the same day)
     * @param carriers the carriers the shop hands parcels to, offered when a shipment is entered
     */
    public record Shipping(@Min(0) @Max(30) int handlingDays, @NotNull List<@Valid Carrier> carriers) {

        /** The carrier with this name, ignoring case. */
        public Optional<Carrier> carrier(String name) {
            return carriers.stream().filter(carrier -> carrier.name().equalsIgnoreCase(name)).findFirst();
        }
    }

    /**
     * @param trackingUrl the carrier's tracking page; {@code {trackingNumber}} is replaced by the
     *     parcel's number. Empty if the carrier has none.
     */
    public record Carrier(@NotBlank @Size(max = 50) String name, String trackingUrl) {

        @AssertTrue(message = "A tracking URL must start with https:// and contain {trackingNumber}")
        public boolean isTrackingUrlValid() {
            return trackingUrl == null || trackingUrl.isBlank()
                    || (trackingUrl.startsWith("https://") && trackingUrl.contains("{trackingNumber}"));
        }

        /** The tracking page of one parcel, or null if the carrier has none. */
        public String trackingUrlFor(String trackingNumber) {
            if (trackingUrl == null || trackingUrl.isBlank()) {
                return null;
            }
            return trackingUrl.replace(
                    "{trackingNumber}", URLEncoder.encode(trackingNumber, StandardCharsets.UTF_8));
        }
    }

    /**
     * Payment deadlines of unpaid orders; when they pass, the order is cancelled and its
     * animals go back on sale.
     *
     * @param bankTransferPaymentDays days (until the end of the day) to transfer the money
     * @param cardPaymentMinutes minutes to complete an online payment that was started
     * @param maxUnpaidPerCustomer unpaid orders one customer can have at a time, so nobody can
     *     reserve the whole stock without paying
     */
    public record Orders(
            @Min(1) @Max(60) int bankTransferPaymentDays,
            @Min(15) @Max(1440) int cardPaymentMinutes,
            @Min(1) @Max(100) int maxUnpaidPerCustomer) {}

    /**
     * Who runs the shop, as the law requires it to be shown (§ 5 DDG): on the legal notice and in
     * the emails about orders. Without the required details no orders are accepted.
     *
     * @param name the company's full name with its legal form, or the owner's first and last name
     * @param representative who represents a company (e.g. the managing director), if any
     * @param street street and house number; a P.O. box is not enough
     * @param country ISO 3166-1 alpha-2 code
     * @param register register court and number, if registered (e.g. "Amtsgericht Berlin, HRB 1")
     * @param vatId VAT identification number, if any
     */
    public record Operator(
            String name,
            String representative,
            String street,
            String postalCode,
            String city,
            @Pattern(regexp = "[A-Z]{2}") String country,
            String email,
            String phone,
            String register,
            String vatId) {

        public boolean isConfigured() {
            return !blank(name) && !blank(street) && !blank(postalCode) && !blank(city) && !blank(country)
                    && !blank(email) && !blank(phone);
        }

        private static boolean blank(String value) {
            return value == null || value.isBlank();
        }
    }

    /**
     * @param textsReady the owner confirms that terms, privacy policy, withdrawal and shipping
     *     information on the site are final. Customers accept them with every order, so no orders
     *     are accepted before.
     */
    public record Legal(boolean textsReady) {}

    /**
     * The shop's bank account, shown to customers who pay by bank transfer. Without an
     * IBAN the payment method is not offered.
     */
    public record BankTransfer(String accountHolder, String iban, String bic, String bankName) {

        public boolean isConfigured() {
            return iban != null && !iban.isBlank() && accountHolder != null && !accountHolder.isBlank();
        }
    }

    /**
     * Stripe account for online payments (cards, Apple Pay, Google Pay). Offered only when
     * all three values are set; the publishable key is the only one sent to browsers.
     *
     * @param webhookSecret signing secret of the webhook endpoint ({@code whsec_…})
     */
    public record Stripe(String secretKey, String publishableKey, String webhookSecret) {

        public boolean isConfigured() {
            return !blank(secretKey) && !blank(publishableKey) && !blank(webhookSecret);
        }

        /** Test keys: payments are simulated and the Dashboard links point to test data. */
        public boolean isTestMode() {
            return !blank(secretKey) && (secretKey.startsWith("sk_test_") || secretKey.startsWith("rk_test_"));
        }

        /** All three or none: a half-configured account would take payments it never hears back about. */
        @AssertTrue(message = "STRIPE_SECRET_KEY, STRIPE_PUBLISHABLE_KEY and STRIPE_WEBHOOK_SECRET must be set together")
        public boolean isCompleteOrEmpty() {
            return isConfigured() || (blank(secretKey) && blank(publishableKey) && blank(webhookSecret));
        }

        /** Test keys and live keys must not be mixed. */
        @AssertTrue(message = "Stripe keys must both be test keys or both be live keys")
        public boolean isOneMode() {
            if (!isConfigured()) {
                return true;
            }
            boolean testSecret = secretKey.startsWith("sk_test_") || secretKey.startsWith("rk_test_");
            return testSecret == publishableKey.startsWith("pk_test_");
        }

        private static boolean blank(String value) {
            return value == null || value.isBlank();
        }
    }

    /**
     * PayPal account (a REST app in the PayPal Developer Dashboard) for payments with PayPal.
     * Offered only when client id, secret and webhook id are set; the client id is the only value
     * sent to browsers.
     *
     * @param webhookId id of the webhook registered for {@code /api/v1/webhooks/paypal}; PayPal
     *     needs it to confirm that a delivery is genuine
     * @param environment {@code sandbox} (test accounts, no real money) or {@code live}
     * @param timeout for each call to PayPal's API
     */
    public record PayPal(
            String clientId,
            String clientSecret,
            String webhookId,
            @NotNull @Pattern(regexp = "sandbox|live") String environment,
            @NotNull Duration timeout) {

        public boolean isConfigured() {
            return !blank(clientId) && !blank(clientSecret) && !blank(webhookId);
        }

        /** Sandbox: payments are simulated with PayPal's test accounts. */
        public boolean isSandbox() {
            return !"live".equals(environment);
        }

        /** PayPal's REST API for this environment. */
        public URI apiBase() {
            return URI.create(isSandbox() ? "https://api-m.sandbox.paypal.com" : "https://api-m.paypal.com");
        }

        /** All three or none: a half-configured account would take payments it never hears back about. */
        @AssertTrue(message = "PAYPAL_CLIENT_ID, PAYPAL_CLIENT_SECRET and PAYPAL_WEBHOOK_ID must be set together")
        public boolean isCompleteOrEmpty() {
            return isConfigured() || (blank(clientId) && blank(clientSecret) && blank(webhookId));
        }

        private static boolean blank(String value) {
            return value == null || value.isBlank();
        }
    }

    /**
     * "Sign in with Google" (ADR-014): an OAuth client of type "Web application" in the Google
     * Cloud console. Offered only when both values are set. The redirect URI to register there is
     * {@code <app.base-url>/api/v1/auth/google/callback}.
     *
     * @param timeout for each call to Google (code exchange, Google's signing keys)
     */
    public record Google(String clientId, String clientSecret, @NotNull Duration timeout) {

        public boolean isConfigured() {
            return !blank(clientId) && !blank(clientSecret);
        }

        @AssertTrue(message = "GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET must be set together")
        public boolean isCompleteOrEmpty() {
            return isConfigured() || (blank(clientId) && blank(clientSecret));
        }

        private static boolean blank(String value) {
            return value == null || value.isBlank();
        }
    }

    /**
     * How long personal data is kept where no law requires longer (docs/DATABASE.md §6).
     *
     * @param sentEmails delivered emails: the text is erased right after sending; recipient and
     *     subject are deleted after this period
     * @param failedEmails emails that could not be delivered (kept for investigation)
     * @param auditIpAddresses IP addresses in the audit log are erased after this period; the
     *     entries themselves stay
     * @param contactMessages contact form messages are deleted after this period
     * @param withdrawals withdrawals from a contract: business letters, kept as long as commercial
     *     law requires
     * @param paymentWebhookEvents processed payment webhook deliveries (no personal data; kept
     *     to recognise repeated deliveries and to trace payment problems)
     */
    public record Retention(
            @NotNull Duration sentEmails,
            @NotNull Duration failedEmails,
            @NotNull Duration auditIpAddresses,
            @NotNull Duration contactMessages,
            @NotNull Duration withdrawals,
            @NotNull Duration paymentWebhookEvents) {}

    /** Optional first administrator, created at startup when no admin exists yet. */
    public record AdminBootstrap(String email, String password) {

        public boolean isConfigured() {
            return email != null && !email.isBlank() && password != null && !password.isBlank();
        }
    }

    /** Orders are only accepted once customers can see who sells to them and on which terms. */
    public boolean isOpenForOrders() {
        return operator.isConfigured() && legal.textsReady();
    }

    /** A token bucket: {@code capacity} requests per {@code period}. */
    public record RateLimit(@Min(1) int capacity, @NotNull Duration period) {}

    public RateLimit rateLimit(String name) {
        RateLimit limit = rateLimits == null ? null : rateLimits.get(name);
        if (limit == null) {
            throw new IllegalStateException("No rate limit configured for '" + name + "'");
        }
        return limit;
    }
}
