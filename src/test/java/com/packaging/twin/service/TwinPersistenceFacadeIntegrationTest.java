package com.packaging.twin.service;

import com.packaging.twin.model.entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/init_test_db.sql")
class TwinPersistenceFacadeIntegrationTest {

    @Autowired
    private TwinPersistenceFacade persistenceFacade;

    @Autowired
    private ProductionBatchService productionBatchService;

    @Autowired
    private QualityRecordService qualityRecordService;

    @Autowired
    private AgvMissionService agvMissionService;

    @Autowired
    private ParameterChangeHistoryService parameterChangeHistoryService;

    @Autowired
    private DeviceOeeHourlyService deviceOeeHourlyService;

    @Test
    @Transactional
    void testSaveProductionBatch() {
        ProductionBatch batch = new ProductionBatch();
        batch.setBatchId("BATCH-TEST-001");
        batch.setLineId("lineA");
        batch.setMaterialId("MAT_RAW_001");
        batch.setBatchStatus("running");
        batch.setStartTime(LocalDateTime.now());
        batch.setPlannedQty(1000);
        batch.setActualQty(0);
        batch.setGoodQty(0);
        batch.setBadQty(0);

        persistenceFacade.saveProductionBatch(batch);

        ProductionBatch saved = productionBatchService.getById("BATCH-TEST-001");
        assertNotNull(saved);
        assertEquals("running", saved.getBatchStatus());
        assertEquals(1000, saved.getPlannedQty());
    }

    @Test
    @Transactional
    void testSaveQualityRecord() {
        QualityRecord record = new QualityRecord();
        record.setLineId("lineA");
        record.setDeviceId("VISION_01");
        record.setBatchNo("BATCH-TEST-001");
        record.setGrade("good");
        record.setResult("pass");
        record.setWeight(500.5);

        persistenceFacade.saveQualityRecord(record);

        assertNotNull(record.getRecordId());
        assertTrue(record.getRecordId() > 0);
    }

    @Test
    @Transactional
    void testSaveAgvMission() {
        AgvMission mission = new AgvMission();
        mission.setAgvId("AGV_01");
        mission.setMissionType("transport");
        mission.setFromStation("station_01");
        mission.setToStation("station_02");
        mission.setCargoWeight(100.0);
        mission.setStatus("pending");
        mission.setCreatedAt(LocalDateTime.now());

        persistenceFacade.saveAgvMission(mission);

        assertNotNull(mission.getMissionId());
        assertTrue(mission.getMissionId() > 0);
    }

    @Test
    @Transactional
    void testSaveParameterChangeHistory() {
        String deviceId = "WEIGH_01";
        String paramName = "speed";
        Object oldValue = 40;
        Object newValue = 50;

        persistenceFacade.saveParameterChangeHistory(deviceId, paramName, oldValue, newValue);

        assertEquals(1, parameterChangeHistoryService.count());
    }

    @Test
    @Transactional
    void testSaveDeviceOeeHourly() {
        DeviceOeeHourly oee = new DeviceOeeHourly();
        oee.setDeviceId("WEIGH_01");
        oee.setStatDate(java.time.LocalDate.now());
        oee.setStatHour(10);
        oee.setAvailability(95.5);
        oee.setPerformance(88.2);
        oee.setQualityRate(99.0);
        oee.setOee(83.0);
        oee.setRunTimeMinutes(55);
        oee.setStopTimeMinutes(5);
        oee.setProcessedCount(100);

        persistenceFacade.saveDeviceOeeHourly(oee);

        assertNotNull(oee.getRecordId());
        assertTrue(oee.getRecordId() > 0);
    }

    @Test
    @Transactional
    void testSaveDeviceOeeHourlyDuplicate() {
        DeviceOeeHourly oee1 = new DeviceOeeHourly();
        oee1.setDeviceId("WEIGH_01");
        oee1.setStatDate(java.time.LocalDate.now());
        oee1.setStatHour(11);
        oee1.setAvailability(90.0);
        oee1.setPerformance(85.0);
        oee1.setQualityRate(98.0);
        oee1.setOee(75.0);
        oee1.setRunTimeMinutes(50);
        oee1.setStopTimeMinutes(10);
        oee1.setProcessedCount(80);

        persistenceFacade.saveDeviceOeeHourly(oee1);

        DeviceOeeHourly oee2 = new DeviceOeeHourly();
        oee2.setDeviceId("WEIGH_01");
        oee2.setStatDate(java.time.LocalDate.now());
        oee2.setStatHour(11);
        oee2.setAvailability(95.0);
        oee2.setPerformance(90.0);
        oee2.setQualityRate(99.0);
        oee2.setOee(85.0);
        oee2.setRunTimeMinutes(55);
        oee2.setStopTimeMinutes(5);
        oee2.setProcessedCount(90);

        persistenceFacade.saveDeviceOeeHourly(oee2);

        assertEquals(oee1.getRecordId(), oee2.getRecordId());
        assertEquals(95.0, oee2.getAvailability());
        assertEquals(90, oee2.getProcessedCount());
    }
}
