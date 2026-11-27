package com.damgoodsoftware.subscriber;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class SubscriberServiceTest {

    private static final Instant FIXED_NOW = Instant.parse("2024-01-15T10:00:00Z");

    enum AppSource implements SubscriberSource {
        PAGE_A("source-slug-a");

        private final String slug;

        AppSource(String slug) {
            this.slug = slug;
        }

        @Override
        public String slug() {
            return slug;
        }
    }

    @Mock private SubscriberStore subscriberStore;
    @Mock private ApplicationEventPublisher eventPublisher;

    private SubscriberPolicy policy;
    private SubscriberService subscriberService;

    @BeforeEach
    void setUp() {
        policy = new SubscriberPolicy(true, Set.of());
        subscriberService = new SubscriberService(
                Optional.of(subscriberStore),
                Clock.fixed(FIXED_NOW, ZoneOffset.UTC),
                eventPublisher,
                policy
        );
    }

    @Test
    void subscribe_withStringSource_normalizesEmailAndSourceThenSaves() {
        when(subscriberStore.existsByEmail("user@example.com")).thenReturn(false);

        subscriberService.subscribe("  User@Example.COM  ", "  Source-Slug-A  ");

        var expected = new Subscriber("user@example.com", SimpleSubscriberSource.of("source-slug-a"), FIXED_NOW);
        verify(subscriberStore).save(expected);
        verify(eventPublisher).publishEvent(new SubscriberJoinedEvent(expected));
    }

    @Test
    void subscribe_withTypedSource_preservesSourceType() {
        when(subscriberStore.existsByEmail("user@example.com")).thenReturn(false);

        subscriberService.subscribe("User@Example.com", AppSource.PAGE_A);

        var expected = new Subscriber("user@example.com", AppSource.PAGE_A, FIXED_NOW);
        verify(subscriberStore).save(expected);
        verify(eventPublisher).publishEvent(new SubscriberJoinedEvent(expected));
    }

    @Test
    void subscribe_duplicateEmail_skipsSaveAndEvent() {
        when(subscriberStore.existsByEmail("user@example.com")).thenReturn(true);

        subscriberService.subscribe("User@Example.com", AppSource.PAGE_A);

        verify(subscriberStore, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void subscribe_whenDisabled_skipsStoreAndEvent() {
        policy = new SubscriberPolicy(false, Set.of());
        subscriberService = new SubscriberService(
                Optional.empty(),
                Clock.fixed(FIXED_NOW, ZoneOffset.UTC),
                eventPublisher,
                policy
        );

        subscriberService.subscribe("user@example.com", AppSource.PAGE_A);

        verify(subscriberStore, never()).existsByEmail(any());
        verify(subscriberStore, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void subscribe_sourceOutsideConfiguredAllowList_rejectsSubmission() {
        policy = new SubscriberPolicy(true, Set.of(SimpleSubscriberSource.of("other-source")));
        subscriberService = new SubscriberService(
                Optional.of(subscriberStore),
                Clock.fixed(FIXED_NOW, ZoneOffset.UTC),
                eventPublisher,
                policy
        );

        assertThatThrownBy(() -> subscriberService.subscribe("user@example.com", AppSource.PAGE_A))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("source");

        verify(subscriberStore, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void subscribe_withoutStoreWhenEnabled_failsClearly() {
        assertThatThrownBy(() -> new SubscriberService(
                Optional.empty(),
                Clock.fixed(FIXED_NOW, ZoneOffset.UTC),
                eventPublisher,
                policy
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("no SubscriberStore");
    }

    @Test
    void subscribe_blankEmail_rejectsSubmission() {
        assertThatThrownBy(() -> subscriberService.subscribe("   ", "source-slug-a"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");
    }
}