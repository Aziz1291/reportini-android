package com.aziz.reportini;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ReportTest {

    @Test
    public void defaultConstructor_leavesFieldsEmpty() {
        Report r = new Report();
        assertNull(r.getId());
        assertNull(r.getTitle());
        assertEquals(0.0, r.getLatitude(), 0.0001);
        assertEquals(0.0, r.getLongitude(), 0.0001);
    }

    @Test
    public void parameterizedConstructorAndSetters_storeAllValues() {
        Report r = new Report(
                "Trou dans la route",
                "Voirie",
                "Nid de poule rue Habib Bourguiba",
                36.4561,
                10.7376,
                "En attente",
                "user123"
        );
        r.setId("doc1");

        assertEquals("doc1", r.getId());
        assertEquals("Trou dans la route", r.getTitle());
        assertEquals("Voirie", r.getCategory());
        assertEquals("Nid de poule rue Habib Bourguiba", r.getDescription());
        assertEquals(36.4561, r.getLatitude(), 0.0001);
        assertEquals(10.7376, r.getLongitude(), 0.0001);
        assertEquals("En attente", r.getStatus());
        assertEquals("user123", r.getUserId());
    }
}
