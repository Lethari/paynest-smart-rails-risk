package config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RoutingConfig {

    public static final String LOW_AMOUNTS = "LOW_AMOUNTS";
    public static final String OTHER_AMOUNTS = "OTHER_AMOUNTS";
    public static final String PROVIDER_A = "PROVIDER_A";
    public static final String PROVIDER_B = "PROVIDER_B";

    private List<String> providerPriority;
    private Map<String, BigDecimal> thresholds;
    private Map<String, String> amountProviderMapping;
    private Map<String, Set<String>> supportedBanks;

    public RoutingConfig() {
        this.providerPriority = new ArrayList<>();
        this.providerPriority.addAll(List.of(PROVIDER_A, PROVIDER_B));
        this.thresholds = new HashMap<>();
        this.supportedBanks = new HashMap<>();
        this.amountProviderMapping = new HashMap<>();
        this.supportedBanks.put(PROVIDER_A,new HashSet<>(Set.of("FNB", "ABSA")));
        this.supportedBanks.put(PROVIDER_B,new HashSet<>(Set.of("STANDARD_BANK", "CAPITEC")));
        this.thresholds.put(LOW_AMOUNTS, new BigDecimal("1000.00"));
        this.amountProviderMapping.put(LOW_AMOUNTS, PROVIDER_A);
        this.amountProviderMapping.put(OTHER_AMOUNTS, PROVIDER_B);
    }

    // Getters and setters for the configuration properties
    public List<String> getProviderPriority() {
        return providerPriority;
    }

    public void setProviderPriority(List<String> providerPriority) {
        this.providerPriority = providerPriority == null
                ? new ArrayList<>()
                : new ArrayList<>(providerPriority);
    }

    public Map<String, BigDecimal> getThresholds() {
        return thresholds;
    }

    public Map<String, String> getAmountProviderMapping() {
        return amountProviderMapping;
    }

    public void setAmountProviderMapping(Map<String, String> amountProviderMapping) {
        this.amountProviderMapping = amountProviderMapping == null
                ? new HashMap<>()
                : new HashMap<>(amountProviderMapping);
    }

    public void setThresholds(Map<String, BigDecimal> thresholds) {
        this.thresholds = thresholds == null
                ? new HashMap<>()
                : new HashMap<>(thresholds);
    }

    public Map<String, Set<String>> getSupportedBanks() {
        return supportedBanks;
    }

    public void setSupportedBanks(
            Map<String, Set<String>> supportedBanks) {

        this.supportedBanks = new HashMap<>();

        if (supportedBanks != null) {
            supportedBanks.forEach((provider, banks) ->
                    this.supportedBanks.put(
                            provider,
                            new HashSet<>(banks)
                    )
            );
        }
    }
}

