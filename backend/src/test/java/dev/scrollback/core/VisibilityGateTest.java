package dev.scrollback.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VisibilityGateTest {

  private final VisibilityGate gate = new VisibilityGate();

  @Test
  void publicIsOnlyAllowedValue() {
    assertEquals(Visibility.PUBLIC, gate.decide("public"));
    assertTrue(gate.decide("PUBLIC").mayLeaveDevice());
  }

  @Test
  void anythingElseFailsClosed() {
    assertEquals(Visibility.UNKNOWN, gate.decide(null));
    assertEquals(Visibility.UNKNOWN, gate.decide("something-new"));
    assertEquals(Visibility.NON_PUBLIC, gate.decide("needs_auth"));
    assertFalse(gate.decide(null).mayLeaveDevice());
    assertFalse(gate.decide("private").mayLeaveDevice());
  }
}
