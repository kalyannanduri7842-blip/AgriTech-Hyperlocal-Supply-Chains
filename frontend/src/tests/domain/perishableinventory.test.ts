import { fefoBatchAllocatorPolicyCatalog, evaluateFefoBatchAllocatorChain, scoreFefoBatchAllocatorLotExpirySortDispatch } from '../../modules/perishableinventory/fefo-batch-allocator';
import { transpirationShrinkPolicyCatalog, evaluateTranspirationShrinkChain, scoreTranspirationShrinkEvapWeightLoss2Dispatch } from '../../modules/perishableinventory/transpiration-shrink';
import { darkstoreSafetyParPolicyCatalog, evaluateDarkstoreSafetyParChain, scoreDarkstoreSafetyParLeadTimeHrs6Dispatch } from '../../modules/perishableinventory/darkstore-safety-par';
import { quarantineLotRecallPolicyCatalog, evaluateQuarantineLotRecallChain, scoreQuarantineLotRecallTraceLotLockoutDispatch } from '../../modules/perishableinventory/quarantine-lot-recall';
import { cycleCountVariancePolicyCatalog, evaluateCycleCountVarianceChain, scoreCycleCountVarianceBlindBinRecountDispatch } from '../../modules/perishableinventory/cycle-count-variance';

describe('AgriConnect perishableinventory supply modules', () => {
  it('evaluates FefoBatchAllocator supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of fefoBatchAllocatorPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateFefoBatchAllocatorChain(metrics);
    expect(passed.totalPolicies).toBe(fefoBatchAllocatorPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = fefoBatchAllocatorPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateFefoBatchAllocatorChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreFefoBatchAllocatorLotExpirySortDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates TranspirationShrink supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of transpirationShrinkPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateTranspirationShrinkChain(metrics);
    expect(passed.totalPolicies).toBe(transpirationShrinkPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = transpirationShrinkPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateTranspirationShrinkChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreTranspirationShrinkEvapWeightLoss2Dispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates DarkstoreSafetyPar supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of darkstoreSafetyParPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateDarkstoreSafetyParChain(metrics);
    expect(passed.totalPolicies).toBe(darkstoreSafetyParPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = darkstoreSafetyParPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateDarkstoreSafetyParChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreDarkstoreSafetyParLeadTimeHrs6Dispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates QuarantineLotRecall supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of quarantineLotRecallPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateQuarantineLotRecallChain(metrics);
    expect(passed.totalPolicies).toBe(quarantineLotRecallPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = quarantineLotRecallPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateQuarantineLotRecallChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreQuarantineLotRecallTraceLotLockoutDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates CycleCountVariance supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of cycleCountVariancePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateCycleCountVarianceChain(metrics);
    expect(passed.totalPolicies).toBe(cycleCountVariancePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = cycleCountVariancePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateCycleCountVarianceChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreCycleCountVarianceBlindBinRecountDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
