package it.pagopa.infrastructure.fuzzing;

import it.pagopa.infrastructure.objectgraph.Node;
import it.pagopa.infrastructure.objectgraph.NodeSelector;
import it.pagopa.infrastructure.objectgraph.NodeSelectors;
import it.pagopa.infrastructure.objectgraph.ObjectGraph;

import java.util.Arrays;
import java.util.List;

public final class PersonalDataRule implements FuzzRule {
    @Override
    public NodeSelector selector() {
        return NodeSelectors.scalar();
    }

    @Override
    public List<FuzzMutation> mutationsFor(Node node, ObjectGraph graph) {
        if (node.javaType() != String.class) {
            return List.of();
        }
        return Arrays.stream(PersonalDataSample.values())
                .map(sample -> new FuzzMutation(sample.scenario(), FuzzMutationKind.REPLACE, sample.uniqueValue()))
                .toList();
    }
}
