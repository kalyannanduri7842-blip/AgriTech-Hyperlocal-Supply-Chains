import { parametricRainTrigPolicyCatalog, evaluateParametricRainTrigChain, scoreParametricRainTrigAwsRainDeficitDispatch } from '../../modules/parametricrisk/parametric-rain-trig';
import { heatwaveYieldCoverPolicyCatalog, evaluateHeatwaveYieldCoverChain, scoreHeatwaveYieldCoverMax42c3daysDispatch } from '../../modules/parametricrisk/heatwave-yield-cover';
import { transitSpoilageInsPolicyCatalog, evaluateTransitSpoilageInsChain, scoreTransitSpoilageInsReeferFailClaimDispatch } from '../../modules/parametricrisk/transit-spoilage-ins';
import { cropLoanSubventionPolicyCatalog, evaluateCropLoanSubventionChain, scoreCropLoanSubventionKcc3lInterest4Dispatch } from '../../modules/parametricrisk/crop-loan-subvention';
import { warehouseNwrPledgePolicyCatalog, evaluateWarehouseNwrPledgeChain, scoreWarehouseNwrPledgeEwr70pctLtvDispatch } from '../../modules/parametricrisk/warehouse-nwr-pledge';

describe('AgriConnect parametricrisk supply modules', () => {
  it('evaluates ParametricRainTrig supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of parametricRainTrigPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateParametricRainTrigChain(metrics);
    expect(passed.totalPolicies).toBe(parametricRainTrigPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = parametricRainTrigPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateParametricRainTrigChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreParametricRainTrigAwsRainDeficitDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates HeatwaveYieldCover supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of heatwaveYieldCoverPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateHeatwaveYieldCoverChain(metrics);
    expect(passed.totalPolicies).toBe(heatwaveYieldCoverPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = heatwaveYieldCoverPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateHeatwaveYieldCoverChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreHeatwaveYieldCoverMax42c3daysDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates TransitSpoilageIns supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of transitSpoilageInsPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateTransitSpoilageInsChain(metrics);
    expect(passed.totalPolicies).toBe(transitSpoilageInsPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = transitSpoilageInsPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateTransitSpoilageInsChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreTransitSpoilageInsReeferFailClaimDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates CropLoanSubvention supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of cropLoanSubventionPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateCropLoanSubventionChain(metrics);
    expect(passed.totalPolicies).toBe(cropLoanSubventionPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = cropLoanSubventionPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateCropLoanSubventionChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreCropLoanSubventionKcc3lInterest4Dispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates WarehouseNwrPledge supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of warehouseNwrPledgePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateWarehouseNwrPledgeChain(metrics);
    expect(passed.totalPolicies).toBe(warehouseNwrPledgePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = warehouseNwrPledgePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateWarehouseNwrPledgeChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreWarehouseNwrPledgeEwr70pctLtvDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
