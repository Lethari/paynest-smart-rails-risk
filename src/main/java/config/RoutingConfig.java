package config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RoutingConfig {

    public static final String PROVIDER_A = "PROVIDER_A";
    public static final String PROVIDER_B = "PROVIDER_B";

    private List<String> providerPriority;
    private List<ProviderRoutingPolicy> providerRoutingPolicies;
    private Map<String, Set<String>> supportedBanks;

    public RoutingConfig() {
        this.providerPriority = new ArrayList<>();
        this.providerPriority.addAll(List.of(PROVIDER_A, PROVIDER_B));
        this.supportedBanks = new HashMap<>();
        this.providerRoutingPolicies = new ArrayList<>(List.of(
                new ProviderRoutingPolicy(
                        "LOW_AMOUNT_PROVIDER_A", 2, PROVIDER_A,
                        null, false, new BigDecimal("1000.00"), true),
                new ProviderRoutingPolicy(
                        "HIGH_AMOUNT_PROVIDER_B", 3, PROVIDER_B,
                        new BigDecimal("1000.00"), false, null, false)));
        this.supportedBanks.put(PROVIDER_A, new HashSet<>(Set.of("FNB", "ABSA")));
        this.supportedBanks.put(PROVIDER_B, new HashSet<>(Set.of("STANDARD_BANK", "CAPITEC")));
    }

    public List<String> getProviderPriority() {
        return providerPriority;
    }

    public void setProviderPriority(List<String> providerPriority) {
        this.providerPriority = providerPriority == null
                ? new ArrayList<>()
                : new ArrayList<>(providerPriority);
    }

    public List<ProviderRoutingPolicy> getProviderRoutingPolicies() {
        return List.copyOf(providerRoutingPolicies);
    }

    public void setProviderRoutingPolicies(List<ProviderRoutingPolicy> providerRoutingPolicies) {
        this.providerRoutingPolicies = providerRoutingPolicies == null
                ? new ArrayList<>()
                : new ArrayList<>(providerRoutingPolicies);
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

