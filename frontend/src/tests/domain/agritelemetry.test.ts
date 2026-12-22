import { lorawanPacketGuardPolicyCatalog, evaluateLorawanPacketGuardChain, scoreLorawanPacketGuardSnrRssiFloorDispatch } from '../../modules/agritelemetry/lorawan-packet-guard';
import { weighbridgeBtSyncPolicyCatalog, evaluateWeighbridgeBtSyncChain, scoreWeighbridgeBtSyncRs232ChecksumDispatch } from '../../modules/agritelemetry/weighbridge-bt-sync';
import { dripValveActuatorPolicyCatalog, evaluateDripValveActuatorChain, scoreDripValveActuatorSoilKpaThreshDispatch } from '../../modules/agritelemetry/drip-valve-actuator';
import { coldroomEdgeBufferPolicyCatalog, evaluateColdroomEdgeBufferChain, scoreColdroomEdgeBufferMqttQos1SpoolDispatch } from '../../modules/agritelemetry/coldroom-edge-buffer';
import { solarInverterHealthPolicyCatalog, evaluateSolarInverterHealthChain, scoreSolarInverterHealthMpptEfficiencyDispatch } from '../../modules/agritelemetry/solar-inverter-health';

describe('AgriConnect agritelemetry supply modules', () => {
  it('evaluates LorawanPacketGuard supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of lorawanPacketGuardPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateLorawanPacketGuardChain(metrics);
    expect(passed.totalPolicies).toBe(lorawanPacketGuardPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = lorawanPacketGuardPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateLorawanPacketGuardChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreLorawanPacketGuardSnrRssiFloorDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates WeighbridgeBtSync supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of weighbridgeBtSyncPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateWeighbridgeBtSyncChain(metrics);
    expect(passed.totalPolicies).toBe(weighbridgeBtSyncPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = weighbridgeBtSyncPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateWeighbridgeBtSyncChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreWeighbridgeBtSyncRs232ChecksumDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates DripValveActuator supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of dripValveActuatorPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateDripValveActuatorChain(metrics);
    expect(passed.totalPolicies).toBe(dripValveActuatorPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = dripValveActuatorPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateDripValveActuatorChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreDripValveActuatorSoilKpaThreshDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ColdroomEdgeBuffer supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of coldroomEdgeBufferPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateColdroomEdgeBufferChain(metrics);
    expect(passed.totalPolicies).toBe(coldroomEdgeBufferPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = coldroomEdgeBufferPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateColdroomEdgeBufferChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreColdroomEdgeBufferMqttQos1SpoolDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates SolarInverterHealth supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of solarInverterHealthPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateSolarInverterHealthChain(metrics);
    expect(passed.totalPolicies).toBe(solarInverterHealthPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = solarInverterHealthPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateSolarInverterHealthChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreSolarInverterHealthMpptEfficiencyDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
