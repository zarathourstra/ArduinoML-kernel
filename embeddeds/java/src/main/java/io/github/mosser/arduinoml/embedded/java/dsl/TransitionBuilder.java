package io.github.mosser.arduinoml.embedded.java.dsl;


import io.github.mosser.arduinoml.kernel.behavioral.Condition;
import io.github.mosser.arduinoml.kernel.behavioral.SignalTransition;
import io.github.mosser.arduinoml.kernel.behavioral.State;
import io.github.mosser.arduinoml.kernel.behavioral.TimeTransition;
import io.github.mosser.arduinoml.kernel.structural.SIGNAL;

public class TransitionBuilder {


    private TransitionTableBuilder parent;

    private State source;

    // Created lazily by when(...): the kind of transition (signal or timed) is
    // only known after from(...), so nothing is attached to the source state yet
    private SignalTransition local;

    TransitionBuilder(TransitionTableBuilder parent, String source) {
        this.parent = parent;
        this.source = parent.findState(source);
    }

    public TransitionBuilder when(String sensor) {
        if (local != null)
            throw new IllegalStateException("when(...) can only be called once per transition, use and(...)");
        local = new SignalTransition();
        source.addTransition(local);
        local.addSensor(parent.findSensor(sensor));
        return this;
    }

    public TransitionBuilder and(String sensor) {
        signalTransition("and").addSensor(parent.findSensor(sensor));
        return this;
    }

    public TransitionBuilder simultaneouslyWithin(long milliseconds) {
        signalTransition("simultaneouslyWithin").setCondition(new Condition(milliseconds));
        return this;
    }

    public TransitionBuilder isHigh() {
        signalTransition("isHigh").setValue(SIGNAL.HIGH);
        local.setTriggerMode(SignalTransition.TriggerMode.LEVEL);
        return this;
    }

    public TransitionBuilder isLow() {
        signalTransition("isLow").setValue(SIGNAL.LOW);
        local.setTriggerMode(SignalTransition.TriggerMode.LEVEL);
        return this;
    }

    public TransitionBuilder isPressed() {
        signalTransition("isPressed").setTriggerMode(SignalTransition.TriggerMode.PRESSED);
        return this;
    }

    /**
     * Declares a timed transition: the source state is left once it has been
     * active for the given number of milliseconds.
     */
    public TimedTransitionBuilder after(int milliseconds) {
        if (local != null)
            throw new IllegalStateException("after(...) cannot be combined with a sensor condition");
        if (milliseconds <= 0)
            throw new IllegalArgumentException("Delay must be strictly positive: [" + milliseconds + "]");
        TimeTransition timed = new TimeTransition();
        timed.setDelay(milliseconds);
        source.addTransition(timed);
        return new TimedTransitionBuilder(parent, timed);
    }

    public TransitionTableBuilder goTo(String state) {
        signalTransition("goTo").validate();
        local.setNext(parent.findState(state));
        return parent;
    }

    private SignalTransition signalTransition(String method) {
        if (local == null)
            throw new IllegalStateException(method + "(...) requires a sensor: call when(...) first");
        return local;
    }


}
