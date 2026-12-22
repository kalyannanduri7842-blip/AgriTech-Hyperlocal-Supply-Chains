import { vernacularSmsRouterPolicyCatalog, evaluateVernacularSmsRouterChain, scoreVernacularSmsRouterDltTemplateIdDispatch } from '../../modules/multichannelalerts/vernacular-sms-router';
import { excursionPagerSlaPolicyCatalog, evaluateExcursionPagerSlaChain, scoreExcursionPagerSlaP1AmmoniaCallDispatch } from '../../modules/multichannelalerts/excursion-pager-sla';
import { payoutReceiptAlertPolicyCatalog, evaluatePayoutReceiptAlertChain, scorePayoutReceiptAlertUtrRefSmsDispatch } from '../../modules/multichannelalerts/payout-receipt-alert';
import { dispatchEtaTrackerPolicyCatalog, evaluateDispatchEtaTrackerChain, scoreDispatchEtaTrackerGateArrival15mDispatch } from '../../modules/multichannelalerts/dispatch-eta-tracker';
import { digestQuotaGuardPolicyCatalog, evaluateDigestQuotaGuardChain, scoreDigestQuotaGuardSmsBurstBudgetDispatch } from '../../modules/multichannelalerts/digest-quota-guard';

describe('AgriConnect multichannelalerts supply modules', () => {
  it('evaluates VernacularSmsRouter supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of vernacularSmsRouterPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateVernacularSmsRouterChain(metrics);
    expect(passed.totalPolicies).toBe(vernacularSmsRouterPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = vernacularSmsRouterPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateVernacularSmsRouterChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreVernacularSmsRouterDltTemplateIdDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ExcursionPagerSla supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of excursionPagerSlaPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateExcursionPagerSlaChain(metrics);
    expect(passed.totalPolicies).toBe(excursionPagerSlaPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = excursionPagerSlaPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateExcursionPagerSlaChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreExcursionPagerSlaP1AmmoniaCallDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates PayoutReceiptAlert supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of payoutReceiptAlertPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluatePayoutReceiptAlertChain(metrics);
    expect(passed.totalPolicies).toBe(payoutReceiptAlertPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = payoutReceiptAlertPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluatePayoutReceiptAlertChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scorePayoutReceiptAlertUtrRefSmsDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates DispatchEtaTracker supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of dispatchEtaTrackerPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateDispatchEtaTrackerChain(metrics);
    expect(passed.totalPolicies).toBe(dispatchEtaTrackerPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = dispatchEtaTrackerPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateDispatchEtaTrackerChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreDispatchEtaTrackerGateArrival15mDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates DigestQuotaGuard supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of digestQuotaGuardPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateDigestQuotaGuardChain(metrics);
    expect(passed.totalPolicies).toBe(digestQuotaGuardPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = digestQuotaGuardPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateDigestQuotaGuardChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreDigestQuotaGuardSmsBurstBudgetDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
