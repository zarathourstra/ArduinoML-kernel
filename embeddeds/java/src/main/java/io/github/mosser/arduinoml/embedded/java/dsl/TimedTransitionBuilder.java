package io.github.mosser.arduinoml.embedded.java.dsl;

import io.github.mosser.arduinoml.kernel.behavioral.TimeTransition;

public class TimedTransitionBuilder {

    private TransitionTableBuilder parent;

    private TimeTransition local;

    TimedTransitionBuilder(TransitionTableBuilder parent, TimeTransition local) {
        this.parent = parent;
        this.local = local;
    }

    public TransitionTableBuilder goTo(String state) {
        local.setNext(parent.findState(state));
        return parent;
    }
}
