package com.pwaquatics.shop.security.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RateLimiterTest {

    @Test
    void addressesOfOneIpv6NetworkShareALimit() {
        assertThat(RateLimiter.client("2001:db8:1:2::1"))
                .isEqualTo(RateLimiter.client("2001:db8:1:2:ffff:ffff:ffff:ffff"))
                .isNotEqualTo(RateLimiter.client("2001:db8:1:3::1"));
    }

    @Test
    void everythingElseIsUsedAsItIs() {
        assertThat(RateLimiter.client("203.0.113.7")).isEqualTo("203.0.113.7");
        assertThat(RateLimiter.client("anna@example.com")).isEqualTo("anna@example.com");
        assertThat(RateLimiter.client("\"a:b\"@example.com")).isEqualTo("\"a:b\"@example.com");
    }
}
