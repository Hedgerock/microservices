package net.hedgerock.api.metric;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class LoginCountTotalMetric {
    
    public static final String LOGIN_COUNT_TOTAL_METRIC = "individual_app_login_total_metric";

    private final Counter counter;

    public LoginCountTotalMetric(MeterRegistry registry) {
        this.counter = Counter.builder(LOGIN_COUNT_TOTAL_METRIC).register(registry);
    }

    public void incrementAndCount() {
        counter.increment();
    }
}
