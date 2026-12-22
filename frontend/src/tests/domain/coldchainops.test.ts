import { caGasAtmospherePolicyCatalog, evaluateCaGasAtmosphereChain, scoreCaGasAtmosphereOxygen2pctSetpointDispatch } from '../../modules/coldchainops/ca-gas-atmosphere';
import { thermalExcursionCapPolicyCatalog, evaluateThermalExcursionCapChain, scoreThermalExcursionCapDegreeHourBreachDispatch } from '../../modules/coldchainops/thermal-excursion-cap';
import { potatoSproutCipcPolicyCatalog, evaluatePotatoSproutCipcChain, scorePotatoSproutCipcCuring15c10dDispatch } from '../../modules/coldchainops/potato-sprout-cipc';
import { reeferTruckTelemetryPolicyCatalog, evaluateReeferTruckTelemetryChain, scoreReeferTruckTelemetrySetpointDrift2cDispatch } from '../../modules/coldchainops/reefer-truck-telemetry';
import { backupDgAutostartPolicyCatalog, evaluateBackupDgAutostartChain, scoreBackupDgAutostartAts12sTransferDispatch } from '../../modules/coldchainops/backup-dg-autostart';

describe('AgriConnect coldchainops supply modules', () => {
  it('evaluates CaGasAtmosphere supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of caGasAtmospherePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateCaGasAtmosphereChain(metrics);
    expect(passed.totalPolicies).toBe(caGasAtmospherePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = caGasAtmospherePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateCaGasAtmosphereChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreCaGasAtmosphereOxygen2pctSetpointDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ThermalExcursionCap supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of thermalExcursionCapPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateThermalExcursionCapChain(metrics);
    expect(passed.totalPolicies).toBe(thermalExcursionCapPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = thermalExcursionCapPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateThermalExcursionCapChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreThermalExcursionCapDegreeHourBreachDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates PotatoSproutCipc supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of potatoSproutCipcPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluatePotatoSproutCipcChain(metrics);
    expect(passed.totalPolicies).toBe(potatoSproutCipcPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = potatoSproutCipcPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluatePotatoSproutCipcChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scorePotatoSproutCipcCuring15c10dDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ReeferTruckTelemetry supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of reeferTruckTelemetryPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateReeferTruckTelemetryChain(metrics);
    expect(passed.totalPolicies).toBe(reeferTruckTelemetryPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = reeferTruckTelemetryPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateReeferTruckTelemetryChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreReeferTruckTelemetrySetpointDrift2cDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates BackupDgAutostart supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of backupDgAutostartPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateBackupDgAutostartChain(metrics);
    expect(passed.totalPolicies).toBe(backupDgAutostartPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = backupDgAutostartPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateBackupDgAutostartChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreBackupDgAutostartAts12sTransferDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
