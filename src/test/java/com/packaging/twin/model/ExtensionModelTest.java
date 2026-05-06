package com.packaging.twin.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExtensionModelTest {

    @Test
    void testFeederTwinCreation() {
        FeederTwin twin = new FeederTwin();
        
        assertNotNull(twin);
        assertNotNull(twin.getIdentity());
        assertNotNull(twin.getStatus());
        assertNotNull(twin.getCounters());
    }

    @Test
    void testWeigherTwinCreation() {
        WeigherTwin twin = new WeigherTwin();
        
        assertNotNull(twin);
        assertNotNull(twin.getIdentity());
        assertNotNull(twin.getStatus());
        assertNotNull(twin.getCounters());
    }

    @Test
    void testConveyorTwinCreation() {
        ConveyorTwin twin = new ConveyorTwin();
        
        assertNotNull(twin);
        assertNotNull(twin.getIdentity());
        assertNotNull(twin.getStatus());
        assertNotNull(twin.getCounters());
    }

    @Test
    void testSealerTwinCreation() {
        SealerTwin twin = new SealerTwin();
        
        assertNotNull(twin);
        assertNotNull(twin.getIdentity());
        assertNotNull(twin.getStatus());
        assertNotNull(twin.getCounters());
    }

    @Test
    void testRobotTwinCreation() {
        RobotTwin twin = new RobotTwin();
        
        assertNotNull(twin);
        assertNotNull(twin.getIdentity());
        assertNotNull(twin.getStatus());
        assertNotNull(twin.getCounters());
    }

    @Test
    void testVisionTwinCreation() {
        VisionTwin twin = new VisionTwin();
        
        assertNotNull(twin);
        assertNotNull(twin.getIdentity());
        assertNotNull(twin.getStatus());
        assertNotNull(twin.getCounters());
    }

    @Test
    void testAgvTwinCreation() {
        AgvTwin twin = new AgvTwin();
        
        assertNotNull(twin);
        assertNotNull(twin.getIdentity());
        assertNotNull(twin.getStatus());
        assertNotNull(twin.getCounters());
    }

    @Test
    void testPalletizerTwinCreation() {
        PalletizerTwin twin = new PalletizerTwin();
        
        assertNotNull(twin);
        assertNotNull(twin.getIdentity());
        assertNotNull(twin.getStatus());
        assertNotNull(twin.getCounters());
    }
}
