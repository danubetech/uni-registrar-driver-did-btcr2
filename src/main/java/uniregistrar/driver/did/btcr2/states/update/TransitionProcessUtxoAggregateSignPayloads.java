package uniregistrar.driver.did.btcr2.states.update;

import com.danubetech.btc.connection.BitcoinConnection;
import io.ipfs.api.MerkleNode;
import org.bitcoinj.core.Transaction;
import uniregistrar.driver.did.btcr2.aggregation.AggregationCohort;
import uniregistrar.driver.did.btcr2.data.CASAnnouncement;
import uniregistrar.driver.did.btcr2.data.SMTProof;
import uniregistrar.driver.did.btcr2.data.jsonld.BTCR2Update;
import uniregistrar.driver.did.btcr2.ipfs.IPFSConnection;
import uniregistrar.driver.did.btcr2.operationstate.UpdateOperationState;
import uniregistrar.openapi.model.DidStateFinished;
import uniregistrar.openapi.model.DidStateWait;
import uniregistrar.openapi.model.RegistrarStateOperationState;
import uniregistrar.openapi.model.UpdateState;

import java.util.Base64;
import java.util.List;
import java.util.Map;

public class TransitionProcessUtxoAggregateSignPayloads {

    public static UpdateState transitionToUtxoAggregateSignPayloadsCompleteAggregationSignatures(BitcoinConnection bitcoinConnection, IPFSConnection ipfsConnection, BTCR2Update update, Transaction unsignedBeaconSignal, AggregationCohort aggregationCohort, List<byte[]> utxoAggregateSignPayloads, Map<String, Object> didRegistrationMetadata, Map<String, Object> didDocumentMetadata) {

        // REGISTRATION STATE: operationState

        UpdateOperationState updateOperationState = new UpdateOperationState(
                update.toJson(),
                null,
                Base64.getEncoder().encodeToString(unsignedBeaconSignal.serialize()),
                null,
                utxoAggregateSignPayloads.stream().map(x -> Base64.getEncoder().encodeToString(x)).toList(),
                aggregationCohort.getId());

        Map<String, Object> operationState = updateOperationState.toMap();

        // REGISTRATION STATE: didState.state="wait"

        DidStateWait didStateWait = new DidStateWait();
        didStateWait.setState("wait");
        didStateWait.setWait("completeAggregationSignatures");
        didStateWait.putAdditionalProperty("aggregationCohort", aggregationCohort.getId());

        // REGISTRATION STATE: didRegistrationMetadata

        if (bitcoinConnection != null) didRegistrationMetadata.putAll(bitcoinConnection.getMetadata());
        if (ipfsConnection != null) didRegistrationMetadata.putAll(ipfsConnection.getMetadata());
        didRegistrationMetadata.put("aggregationCohort", aggregationCohort.getMetadata());

        // REGISTRATION STATE: update()

        UpdateState updateState = new UpdateState();
        updateState.setOperationState(new RegistrarStateOperationState(operationState));
        updateState.setDidState(didStateWait);
        updateState.setDidRegistrationMetadata(didRegistrationMetadata);
        updateState.setDidDocumentMetadata(didDocumentMetadata);

        // done

        return updateState;
    }

    public static UpdateState transitionToFinished(BitcoinConnection bitcoinConnection, IPFSConnection ipfsConnection, String txId, BTCR2Update update, CASAnnouncement casAnnouncement, SMTProof smtProof, AggregationCohort aggregationCohort, MerkleNode merkleNodeUpdate, MerkleNode merkleNodeCasAnnouncement, Map<String, Object> didRegistrationMetadata, Map<String, Object> didDocumentMetadata) {

        // REGISTRATION STATE: didState.state="finished"

        DidStateFinished didStateFinished = new DidStateFinished();
        didStateFinished.setState("finished");

        // REGISTRATION STATE: didRegistrationMetadata

        if (bitcoinConnection != null) didRegistrationMetadata.putAll(bitcoinConnection.getMetadata());
        if (ipfsConnection != null) didRegistrationMetadata.putAll(ipfsConnection.getMetadata());
        didRegistrationMetadata.put("aggregationCohort", aggregationCohort.getMetadata());

        // REGISTRATION STATE: didDocumentMetadata

        if (txId != null) didDocumentMetadata.put("txId", txId);
        if (update != null) didDocumentMetadata.put("update", update.getJsonObject());
        if (casAnnouncement != null) didDocumentMetadata.put("casAnnouncement", casAnnouncement.toMap());
        if (smtProof != null) didDocumentMetadata.put("smtProof", smtProof.toMap());
        if (merkleNodeUpdate != null) didDocumentMetadata.put("updateCid", merkleNodeUpdate.hash.toString());
        if (merkleNodeCasAnnouncement != null) didDocumentMetadata.put("casAnnouncementCid", merkleNodeCasAnnouncement.hash.toString());

        // REGISTRATION STATE: update()

        UpdateState updateState = new UpdateState();
        updateState.setDidState(didStateFinished);
        updateState.setDidRegistrationMetadata(didRegistrationMetadata);
        updateState.setDidDocumentMetadata(didDocumentMetadata);

        // done

        return updateState;
    }
}
