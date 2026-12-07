package io.github.mosser.arduinoml.kernel;

import io.github.mosser.arduinoml.kernel.behavioral.Action;
import io.github.mosser.arduinoml.kernel.behavioral.SignalTransition;
import io.github.mosser.arduinoml.kernel.behavioral.State;
import io.github.mosser.arduinoml.kernel.behavioral.TimeTransition;
import io.github.mosser.arduinoml.kernel.generator.ToWiring;
import io.github.mosser.arduinoml.kernel.structural.Actuator;
import io.github.mosser.arduinoml.kernel.structural.SIGNAL;
import io.github.mosser.arduinoml.kernel.structural.Sensor;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class TimeTransitionGenerationTest {

    @Test
    public void timedTransitionLeavesItsSourceStateWithoutBlocking() {
        String wiring = generateLedPulse();

        String litCase = wiring.substring(wiring.indexOf("case lit:"));
        litCase = litCase.substring(0, litCase.indexOf("break;"));

        assertTrue(litCase.contains("digitalWrite(11,HIGH);"));
        assertTrue(litCase.contains("millis() - stateEnteredAt >= 800UL"));
        assertTrue(!litCase.contains("delay("));
        assertTrue(litCase.contains("currentState = waiting;"));
        assertTrue(litCase.indexOf("digitalWrite(11,HIGH);") < litCase.indexOf("millis() - stateEnteredAt"));
        assertTrue(litCase.indexOf("stateEnteredAt = millis();") < litCase.indexOf("currentState = waiting;"));
    }

    @Test
    public void timedTransitionDoesNotDelayOtherStates() {
        String wiring = generateLedPulse();

        String waitingCase = wiring.substring(wiring.indexOf("case waiting:"));
        waitingCase = waitingCase.substring(0, waitingCase.indexOf("break;"));

        assertTrue(waitingCase.contains("digitalWrite(11,LOW);"));
        assertTrue(!waitingCase.contains("delay("));
        assertTrue(waitingCase.contains("stateEnteredAt = millis();"));
    }

    private String generateLedPulse() {
        App app = new App();
        app.setName("temporal_transition");

        Sensor button = new Sensor();
        button.setName("b1");
        button.setPin(9);
        Actuator led = new Actuator();
        led.setName("led1");
        led.setPin(11);
        app.getBricks().add(button);
        app.getBricks().add(led);

        State waiting = new State();
        waiting.setName("waiting");
        waiting.getActions().add(action(led, SIGNAL.LOW));
        State lit = new State();
        lit.setName("lit");
        lit.getActions().add(action(led, SIGNAL.HIGH));
        app.getStates().add(waiting);
        app.getStates().add(lit);
        app.setInitial(waiting);

        SignalTransition pressed = new SignalTransition();
        pressed.addSensor(button);
        pressed.setTriggerMode(SignalTransition.TriggerMode.PRESSED);
        pressed.setNext(lit);
        waiting.addTransition(pressed);

        TimeTransition timeout = new TimeTransition();
        timeout.setDelay(800);
        timeout.setNext(waiting);
        lit.addTransition(timeout);

        ToWiring generator = new ToWiring();
        app.accept(generator);
        return generator.getResult().toString();
    }

    private Action action(Actuator actuator, SIGNAL value) {
        Action action = new Action();
        action.setActuator(actuator);
        action.setValue(value);
        return action;
    }
}
