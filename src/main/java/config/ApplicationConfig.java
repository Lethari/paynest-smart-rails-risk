package config;

import java.math.BigDecimal;
import java.time.Duration;

public class ApplicationConfig {

    private final RoutingConfig routingConfig;
    private final RiskConfig riskConfig;

    public ApplicationConfig() {
        this.routingConfig = new RoutingConfig();
        this.riskConfig = new RiskConfig(
                3,
                Duration.ofMinutes(2),
                new BigDecimal("1000.00"),
                new BigDecimal("10000.00"));
    }

    public RoutingConfig geRoutingConfig() {
        return routingConfig;
    }

    public RiskConfig getRiskConfig() {
        return riskConfig;
    }
    
}
