package RoutingAlgorithm.Raptor;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

import RoutingAlgorithm.DataModels.JourneySegment;
import RoutingAlgorithm.DataModels.Records.Transfer;
import RoutingAlgorithm.DataModels.TransitData;

public class TransfersHandler extends BaseStructures{
    private TransitData transitData;

    public TransfersHandler(TransitData transitData) {
        this.transitData = transitData;
    }

    public void applyTransfers(int k) {
        Set<String> initialTransferCandidates = new HashSet<>(markedStops.getOrDefault(k - 1, Collections.emptySet()));
        initialTransferCandidates.addAll(markedStops.getOrDefault(k, Collections.emptySet())); // Stops marked by
        // processRoute

        if (initialTransferCandidates.isEmpty()) {
            return;
        }
        Queue<String> stopsToCheck = new LinkedList<>(initialTransferCandidates);
        Set<String> processedInThisTransferPhase = new HashSet<>(initialTransferCandidates);

        while (!stopsToCheck.isEmpty()) {
            String fromStopId = stopsToCheck.poll();

            // Get the current best arrival time at the stop
            int arrivalAtFromStop = earliestArrivalTimes.get(k).getOrDefault(fromStopId, INFINITY);
            if (arrivalAtFromStop == INFINITY) {
                continue;
            }
            Set<Transfer> possibleTransfers = transitData.footpathGraph.getOrDefault(fromStopId,
                    Collections.emptySet());
            // Query possible transfers from this stop
            for (Transfer transfer : possibleTransfers) {

                String toStopId = transfer.toStopId();
                int transferTime = transfer.transferTime();

                int arrivalAtToStopViaTransfer = arrivalAtFromStop + transferTime;

                // Get current best known arrival time at stop in round k
                int currentBestArrivalAtToStop = earliestArrivalTimes.get(k).getOrDefault(toStopId, INFINITY);

                // Check if this transfer provides a better time
                if (arrivalAtToStopViaTransfer < currentBestArrivalAtToStop) {
                    // Use thread-safe methods to update shared data structures
                    // This ensures consistency when transfers are applied after parallel route processing
                    updateArrivalTime(k, toStopId, arrivalAtToStopViaTransfer);
                    updatePredecessor(k, toStopId,
                            new JourneySegment(fromStopId, toStopId, null, true, arrivalAtToStopViaTransfer,
                                    arrivalAtFromStop));
                    addMarkedStop(k, toStopId);

                    if (processedInThisTransferPhase.add(toStopId)) {
                        stopsToCheck.offer(toStopId);
                    }

                }

            }
        }
    }

}
