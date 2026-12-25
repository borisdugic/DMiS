package rs.reservations.shared;

import org.slf4j.MDC;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.util.Map;

/** Zajednička infrastruktura: keš, asinhrono izvršavanje, zakazani poslovi, sat. */
@Configuration
@EnableCaching
@EnableAsync
@EnableScheduling
public class AppConfig {

    /**
     * Sat kao bean: servisi pitaju clock za trenutno vreme umesto LocalDateTime.now().
     * U testovima se može podmetnuti fiksni sat.
     */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    /** Prenosi correlation id (MDC) u niti koje izvršavaju @Async metode. */
    @Bean
    public TaskDecorator mdcTaskDecorator() {
        return runnable -> {
            Map<String, String> context = MDC.getCopyOfContextMap();
            return () -> {
                if (context != null) MDC.setContextMap(context);
                try {
                    runnable.run();
                } finally {
                    MDC.clear();
                }
            };
        };
    }
}
