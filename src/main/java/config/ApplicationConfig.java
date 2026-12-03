package config;

public class ApplicationConfig {

    private final RoutingConfig routingConfig;
    private final RiskConfig riskConfig;

    public ApplicationConfig() {
        this.routingConfig = new RoutingConfig();
        this.riskConfig = new RiskConfig(3, java.time.Duration.ofMinutes(2));
    }

    public RoutingConfig geRoutingConfig() {
        return routingConfig;
    }

    public RiskConfig getRiskConfig() {
        return riskConfig;
    }
    
}
