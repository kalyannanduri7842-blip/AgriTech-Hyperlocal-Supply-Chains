import { instantUpiDisbursePolicyCatalog, evaluateInstantUpiDisburseChain, scoreInstantUpiDisburseNpciImpsRailDispatch } from '../../modules/growersettlement/instant-upi-disburse';
import { inputAdvanceDeductPolicyCatalog, evaluateInputAdvanceDeductChain, scoreInputAdvanceDeductSeedFertLedgerDispatch } from '../../modules/growersettlement/input-advance-deduct';
import { fpoDividendPoolPolicyCatalog, evaluateFpoDividendPoolChain, scoreFpoDividendPoolPatronageTonnageDispatch } from '../../modules/growersettlement/fpo-dividend-pool';
import { mandiFeeCessCalcPolicyCatalog, evaluateMandiFeeCessCalcChain, scoreMandiFeeCessCalcApmcMarket1pctDispatch } from '../../modules/growersettlement/mandi-fee-cess-calc';
import { disputeWeightEscrowPolicyCatalog, evaluateDisputeWeightEscrowChain, scoreDisputeWeightEscrowShrinkOverThreshDispatch } from '../../modules/growersettlement/dispute-weight-escrow';

describe('AgriConnect growersettlement supply modules', () => {
  it('evaluates InstantUpiDisburse supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of instantUpiDisbursePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateInstantUpiDisburseChain(metrics);
    expect(passed.totalPolicies).toBe(instantUpiDisbursePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = instantUpiDisbursePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateInstantUpiDisburseChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreInstantUpiDisburseNpciImpsRailDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates InputAdvanceDeduct supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of inputAdvanceDeductPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateInputAdvanceDeductChain(metrics);
    expect(passed.totalPolicies).toBe(inputAdvanceDeductPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = inputAdvanceDeductPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateInputAdvanceDeductChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreInputAdvanceDeductSeedFertLedgerDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates FpoDividendPool supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of fpoDividendPoolPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateFpoDividendPoolChain(metrics);
    expect(passed.totalPolicies).toBe(fpoDividendPoolPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = fpoDividendPoolPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateFpoDividendPoolChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreFpoDividendPoolPatronageTonnageDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates MandiFeeCessCalc supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of mandiFeeCessCalcPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateMandiFeeCessCalcChain(metrics);
    expect(passed.totalPolicies).toBe(mandiFeeCessCalcPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = mandiFeeCessCalcPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateMandiFeeCessCalcChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreMandiFeeCessCalcApmcMarket1pctDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates DisputeWeightEscrow supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of disputeWeightEscrowPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateDisputeWeightEscrowChain(metrics);
    expect(passed.totalPolicies).toBe(disputeWeightEscrowPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = disputeWeightEscrowPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateDisputeWeightEscrowChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreDisputeWeightEscrowShrinkOverThreshDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
