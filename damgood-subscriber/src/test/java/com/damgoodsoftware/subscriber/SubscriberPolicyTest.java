package com.damgoodsoftware.subscriber;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

class SubscriberPolicyTest {

    @Test
    void emptySourceAllowListAllowsAnyNonblankSource() {
        var policy = new SubscriberPolicy(true, Set.of());

        assertThat(policy.isSourceEnabled("landing-soon")).isTrue();
        assertThat(policy.isSourceEnabled("  ")).isFalse();
    }

    @Test
    void configuredSourcesAreNormalizedAndRestrictAllowedSources() {
        var policy = new SubscriberPolicy(true, Set.of(SimpleSubscriberSource.of(" Landing-Soon ")));

        assertThat(policy.isSourceEnabled("landing-soon")).isTrue();
        assertThat(policy.isSourceEnabled("other-page")).isFalse();
    }

    @Test
    void disabledPolicyRejectsAllSources() {
        var policy = new SubscriberPolicy(false, Set.of());

        assertThat(policy.isSourceEnabled("landing-soon")).isFalse();
    }
}
