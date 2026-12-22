import { milkrunVrpSolverPolicyCatalog, evaluateMilkrunVrpSolverChain, scoreMilkrunVrpSolverTimeWindowPickupDispatch } from '../../modules/hyperlocalrouting/milkrun-vrp-solver';
import { darkstoreFefoWavePolicyCatalog, evaluateDarkstoreFefoWaveChain, scoreDarkstoreFefoWaveFefoEarliestExpDispatch } from '../../modules/hyperlocalrouting/darkstore-fefo-wave';
import { lastmileEvTrikePolicyCatalog, evaluateLastmileEvTrikeChain, scoreLastmileEvTrikeBatteryRange45kmDispatch } from '../../modules/hyperlocalrouting/lastmile-ev-trike';
import { crossdockTransferPolicyCatalog, evaluateCrossdockTransferChain, scoreCrossdockTransferInboundOut2hCapDispatch } from '../../modules/hyperlocalrouting/crossdock-transfer';
import { detentionSlaWatchPolicyCatalog, evaluateDetentionSlaWatchChain, scoreDetentionSlaWatchMandiGateWaitDispatch } from '../../modules/hyperlocalrouting/detention-sla-watch';

describe('AgriConnect hyperlocalrouting supply modules', () => {
  it('evaluates MilkrunVrpSolver supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of milkrunVrpSolverPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateMilkrunVrpSolverChain(metrics);
    expect(passed.totalPolicies).toBe(milkrunVrpSolverPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = milkrunVrpSolverPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateMilkrunVrpSolverChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreMilkrunVrpSolverTimeWindowPickupDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates DarkstoreFefoWave supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of darkstoreFefoWavePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateDarkstoreFefoWaveChain(metrics);
    expect(passed.totalPolicies).toBe(darkstoreFefoWavePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = darkstoreFefoWavePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateDarkstoreFefoWaveChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreDarkstoreFefoWaveFefoEarliestExpDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates LastmileEvTrike supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of lastmileEvTrikePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateLastmileEvTrikeChain(metrics);
    expect(passed.totalPolicies).toBe(lastmileEvTrikePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = lastmileEvTrikePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateLastmileEvTrikeChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreLastmileEvTrikeBatteryRange45kmDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates CrossdockTransfer supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of crossdockTransferPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateCrossdockTransferChain(metrics);
    expect(passed.totalPolicies).toBe(crossdockTransferPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = crossdockTransferPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateCrossdockTransferChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreCrossdockTransferInboundOut2hCapDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates DetentionSlaWatch supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of detentionSlaWatchPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateDetentionSlaWatchChain(metrics);
    expect(passed.totalPolicies).toBe(detentionSlaWatchPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = detentionSlaWatchPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateDetentionSlaWatchChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreDetentionSlaWatchMandiGateWaitDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
