package uniregistrar.driver.did.btcr2.operationstate;


import com.fasterxml.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

public record UpdateOperationState(String update, String updateSignPayload, String unsignedBeaconSignal, List<String> utxoSingletonSignPayloads, List<String> utxoAggregateSignPayloads, String aggregationCohortId) {

    private static final JsonMapper jsonMapper = JsonMapper.builder()
            .build();

    public static UpdateOperationState fromMap(Map<String, Object> map) {
        return jsonMapper.convertValue(map, UpdateOperationState.class);
    }

    public Map<String, Object> toMap() {
        return jsonMapper.convertValue(this, Map.class);
    }
}
