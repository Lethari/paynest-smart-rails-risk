package config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RoutingConfig {

    private List<String> providerPriority;

    private Map<String, BigDecimal> thresholds;

    private Map<String, Set<String>> supportedBanks;

    public RoutingConfig() {
        this.providerPriority = new ArrayList<>();
        this.thresholds = new HashMap<>();
        this.supportedBanks = new HashMap<>();
    }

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

