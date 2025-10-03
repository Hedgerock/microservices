package net.hedgerock.api.aspect;

import lombok.RequiredArgsConstructor;
import net.hedgerock.api.metric.LoginCountTotalMetric;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class LoginMetricAspect {

    private final LoginCountTotalMetric loginMetricAspect;

    @AfterReturning("execution(public * net.hedgerock.api.service.TokenService.login(..))")
    public void afterLogin() {
        loginMetricAspect.incrementAndCount();
    }

}
