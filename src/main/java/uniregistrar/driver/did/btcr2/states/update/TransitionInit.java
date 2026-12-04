package uniregistrar.driver.did.btcr2.states.update;

import com.danubetech.btc.connection.BitcoinConnection;
import com.danubetech.keyformats.jose.JWSAlgorithm;
import uniregistrar.driver.did.btcr2.data.jsonld.BTCR2Update;
import uniregistrar.driver.did.btcr2.ipfs.IPFSConnection;
import uniregistrar.driver.did.btcr2.operationstate.UpdateOperationState;
import uniregistrar.openapi.model.*;

import java.net.URI;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class TransitionInit {

    public static UpdateState transitionToInitGetVerificationMethod(BitcoinConnection bitcoinConnection, IPFSConnection ipfsConnection, Map<String, Object> didRegistrationMetadata, Map<String, Object> didDocumentMetadata) {

        Map<String, Object> operationState = Collections.emptyMap();

        // REGISTRATION STATE: verification method template

        VerificationMethodTemplate capabilityInvocationVerificationMethodTemplate = new VerificationMethodTemplate()
                .publicKeyJwk(Map.of("kty", "EC", "crv", "secp256k1"))
                .purpose(List.of("capabilityInvocation"));

        // REGISTRATION STATE: didState.state="action"

        DidStateAction didStateAction = new DidStateAction();
        didStateAction.setState("action");
        didStateAction.setAction("getVerificationMethod");
        didStateAction.setVerificationMethodTemplate(Collections.singletonList(capabilityInvocationVerificationMethodTemplate));

        // REGISTRATION STATE: didRegistrationMetadata

        if (bitcoinConnection != null) didRegistrationMetadata.putAll(bitcoinConnection.getMetadata());
        if (ipfsConnection != null) didRegistrationMetadata.putAll(ipfsConnection.getMetadata());

        // REGISTRATION STATE: update()

        UpdateState updateState = new UpdateState();
        updateState.setOperationState(new RegistrarStateOperationState(operationState));
        updateState.setDidState(didStateAction);
        updateState.setDidRegistrationMetadata(didRegistrationMetadata);
        updateState.setDidDocumentMetadata(didDocumentMetadata);

        // done

        return updateState;
    }

    public static UpdateState transitionToUpdateSignPayload(BitcoinConnection bitcoinConnection, IPFSConnection ipfsConnection, URI verificationMethodId, BTCR2Update update, byte[] updateSignPayload, Map<String, Object> didRegistrationMetadata, Map<String, Object> didDocumentMetadata) {

        // REGISTRATION STATE: operationState

        UpdateOperationState updateOperationState = new UpdateOperationState(
                update.toJson(),
                Base64.getEncoder().encodeToString(updateSignPayload),
                null,
                null,
                null,
                null);

        Map<String, Object> operationState = updateOperationState.toMap();

        // REGISTRATION STATE: signing request

        SigningRequest updateSigningRequest = new SigningRequest()
                .kid(verificationMethodId.toString())
                .alg(JWSAlgorithm.ES256KS)
                .purpose("capabilityInvocation")
                .serializedPayload(Base64.getEncoder().encodeToString(updateSignPayload));

        // REGISTRATION STATE: didState.state="action"

        DidStateAction didStateAction = new DidStateAction();
        didStateAction.setState("action");
        didStateAction.setAction("signPayload");
        didStateAction.setSigningRequest(Map.of("update", updateSigningRequest));

        // REGISTRATION STATE: didRegistrationMetadata

        if (bitcoinConnection != null) didRegistrationMetadata.putAll(bitcoinConnection.getMetadata());
        if (ipfsConnection != null) didRegistrationMetadata.putAll(ipfsConnection.getMetadata());

        // REGISTRATION STATE: update()

        UpdateState updateState = new UpdateState();
        updateState.setOperationState(new RegistrarStateOperationState(operationState));
        updateState.setDidState(didStateAction);
        updateState.setDidRegistrationMetadata(didRegistrationMetadata);
        updateState.setDidDocumentMetadata(didDocumentMetadata);

        // done

        return updateState;
    }
}
