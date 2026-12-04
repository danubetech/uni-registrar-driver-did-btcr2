package uniregistrar.driver.did.btcr2.operationstate;


import com.fasterxml.jackson.databind.json.JsonMapper;

import java.util.Map;

public class CreateOperationState {

    private static final JsonMapper jsonMapper = JsonMapper.builder()
            .build();

    public static CreateOperationState fromMap(Map<String, Object> map) {
        return jsonMapper.convertValue(map, CreateOperationState.class);
    }

    public Map<String, Object> toMap() {
        return jsonMapper.convertValue(this, Map.class);
    }
}
