package de.dauer.migration.renten.common.camunda;

import java.io.Serial;

public class MissingBpmnExecutionContext extends Exception {
    @Serial
    private static final long serialVersionUID = -4349349588967846428L;

    public MissingBpmnExecutionContext() {
        super("Es gibt keinen BPMN Context.");
    }
}
