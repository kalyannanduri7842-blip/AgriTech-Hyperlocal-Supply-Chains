import { intakeSlotQueuePolicyCatalog, evaluateIntakeSlotQueueChain, scoreIntakeSlotQueueTractorDockTurnDispatch } from '../../modules/collectioncenters/intake-slot-queue';
import { returnableCratePoolPolicyCatalog, evaluateReturnableCratePoolChain, scoreReturnableCratePoolRfidRpcCrateIdDispatch } from '../../modules/collectioncenters/returnable-crate-pool';
import { hydrocoolerPulldownPolicyCatalog, evaluateHydrocoolerPulldownChain, scoreHydrocoolerPulldownCoreTemp5cTargetDispatch } from '../../modules/collectioncenters/hydrocooler-pulldown';
import { packhouseSortLinePolicyCatalog, evaluatePackhouseSortLineChain, scorePackhouseSortLineWasherWaxThroughputDispatch } from '../../modules/collectioncenters/packhouse-sort-line';
import { hubCashReconcilePolicyCatalog, evaluateHubCashReconcileChain, scoreHubCashReconcileInstantUpiPayoutDispatch } from '../../modules/collectioncenters/hub-cash-reconcile';

describe('AgriConnect collectioncenters supply modules', () => {
  it('evaluates IntakeSlotQueue supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of intakeSlotQueuePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateIntakeSlotQueueChain(metrics);
    expect(passed.totalPolicies).toBe(intakeSlotQueuePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = intakeSlotQueuePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateIntakeSlotQueueChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreIntakeSlotQueueTractorDockTurnDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ReturnableCratePool supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of returnableCratePoolPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateReturnableCratePoolChain(metrics);
    expect(passed.totalPolicies).toBe(returnableCratePoolPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = returnableCratePoolPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateReturnableCratePoolChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreReturnableCratePoolRfidRpcCrateIdDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates HydrocoolerPulldown supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of hydrocoolerPulldownPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateHydrocoolerPulldownChain(metrics);
    expect(passed.totalPolicies).toBe(hydrocoolerPulldownPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = hydrocoolerPulldownPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateHydrocoolerPulldownChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreHydrocoolerPulldownCoreTemp5cTargetDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates PackhouseSortLine supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of packhouseSortLinePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluatePackhouseSortLineChain(metrics);
    expect(passed.totalPolicies).toBe(packhouseSortLinePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = packhouseSortLinePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluatePackhouseSortLineChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scorePackhouseSortLineWasherWaxThroughputDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates HubCashReconcile supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of hubCashReconcilePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateHubCashReconcileChain(metrics);
    expect(passed.totalPolicies).toBe(hubCashReconcilePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = hubCashReconcilePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateHubCashReconcileChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreHubCashReconcileInstantUpiPayoutDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
