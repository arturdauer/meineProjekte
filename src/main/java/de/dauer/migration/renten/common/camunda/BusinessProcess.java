package de.dauer.migration.renten.common.camunda;

import lombok.SneakyThrows;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.impl.context.BpmnExecutionContext;
import org.camunda.bpm.engine.impl.context.Context;
import org.springframework.stereotype.Component;

@Component
public class BusinessProcess {

    /**
     * @return Liefert den aktuellen Camunda Ausführungskontext
     */
    @SneakyThrows
    public DelegateExecution getCurrentExecution() {
        final BpmnExecutionContext bpmnExecutionContext = Context.getBpmnExecutionContext();
        if (bpmnExecutionContext == null) {
            throw new MissingBpmnExecutionContext();
        }
        return bpmnExecutionContext.getExecution();
    }

    /**
     * Generische Convenience Methode, um eine Prozessvariable auszulesen
     *
     * @param variableName Variablenname
     * @param <T>          generischer Typ der Prozessvariable
     * @return Wert der Prozessvariable
     */
    public <T> T getCurrentVariable(final String variableName) {
        return (T) getCurrentExecution().getVariable(variableName);
    }

    /**
     * Generische Convenience Methode zm Setzen einer Prozessvariable
     *
     * @param variableName Name der Prozessvariable
     * @param value        Wert der Prozessvariable
     * @param <T>          generischer Typ der Prozessvariable
     */
    public <T> void setCurrentVariable(final String variableName, final T value) {
        getCurrentExecution().setVariable(variableName, value);
    }
}
