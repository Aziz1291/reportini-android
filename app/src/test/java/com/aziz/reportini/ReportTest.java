package com.aziz.reportini;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ReportTest {

    @Test
    public void defaultConstructor_leavesFieldsEmpty() {
        Report r = new Report();
        assertNull(r.title);
        assertEquals(0.0, r.latitude, 0.0001);
        assertEquals(0.0, r.longitude, 0.0001);
    }

    @Test
    public void parameterizedConstructor_storesAllValues() {
        Report r = new Report(
                "Trou dans la route",
                "Voirie",
                "Nid de poule rue Habib Bourguiba",
                36.4561,
                10.7376,
                "En attente"
        );

        assertEquals("Trou dans la route", r.title);
        assertEquals("Voirie", r.category);
        assertEquals("Nid de poule rue Habib Bourguiba", r.description);
        assertEquals(36.4561, r.latitude, 0.0001);
        assertEquals(10.7376, r.longitude, 0.0001);
        assertEquals("En attente", r.status);
    }
}
