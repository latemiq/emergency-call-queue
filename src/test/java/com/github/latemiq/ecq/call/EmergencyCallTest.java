package com.github.latemiq.ecq.call;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmergencyCallTest {

    @Test
    void newCallIsWaitingInQueue() {
        EmergencyCall a = EmergencyCall.register("+48123", "Kraków", CallType.FIRE, Instant.now());
        assertThat(a.getStatus()).isEqualTo(CallStatus.WAITING);
        assertThat(a.getId()).isNotNull();
    }

    @Test
    void eachCallGetsUniqueId() {
        EmergencyCall a = EmergencyCall.register("+48123", "Kraków", CallType.FIRE, Instant.now());
        EmergencyCall b = EmergencyCall.register("+48123", "Kraków", CallType.FIRE, Instant.now());

        assertThat(a.getId()).isNotEqualTo(b.getId());
    }

    @Test
    void assignmentStatusAndDispatcher() {
        EmergencyCall call = EmergencyCall.register("48124","City", CallType.FIRE, Instant.now());

        call.assignTo("disp-1");

        assertThat(call.getStatus()).isEqualTo(CallStatus.ASSIGNED);
        assertThat(call.getDispatcherId()).isEqualTo("disp-1");
    }

    @Test
    void cannotAssignCallTwice() {
        EmergencyCall call = EmergencyCall.register("48124", "Kraków", CallType.FIRE, Instant.now());
        call.assignTo("disp-1");

        assertThatThrownBy(() -> call.assignTo("disp-2"))
                .isInstanceOf(IllegalCallTransitionException.class);

        assertThat(call.getDispatcherId()).isEqualTo("disp-1");
    }
}