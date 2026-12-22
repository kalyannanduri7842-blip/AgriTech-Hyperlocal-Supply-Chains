import { kiranaBnplScorePolicyCatalog, evaluateKiranaBnplScoreChain, scoreKiranaBnplScoreGstFilingRegularDispatch } from '../../modules/b2bcreditledger/kirana-bnpl-score';
import { sandboxWebhookVerifyPolicyCatalog, evaluateSandboxWebhookVerifyChain, scoreSandboxWebhookVerifyHmacSha256SigDispatch } from '../../modules/b2bcreditledger/sandbox-webhook-verify';
import { splitMarketplaceTxPolicyCatalog, evaluateSplitMarketplaceTxChain, scoreSplitMarketplaceTxFarmerPoolShareDispatch } from '../../modules/b2bcreditledger/split-marketplace-tx';
import { damageCreditNotePolicyCatalog, evaluateDamageCreditNoteChain, scoreDamageCreditNoteSpoilagePhotoAiDispatch } from '../../modules/b2bcreditledger/damage-credit-note';
import { settlementZeroSumPolicyCatalog, evaluateSettlementZeroSumChain, scoreSettlementZeroSumEscrowInVsOutDispatch } from '../../modules/b2bcreditledger/settlement-zero-sum';

describe('AgriConnect b2bcreditledger supply modules', () => {
  it('evaluates KiranaBnplScore supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of kiranaBnplScorePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateKiranaBnplScoreChain(metrics);
    expect(passed.totalPolicies).toBe(kiranaBnplScorePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = kiranaBnplScorePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateKiranaBnplScoreChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreKiranaBnplScoreGstFilingRegularDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates SandboxWebhookVerify supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of sandboxWebhookVerifyPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateSandboxWebhookVerifyChain(metrics);
    expect(passed.totalPolicies).toBe(sandboxWebhookVerifyPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = sandboxWebhookVerifyPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateSandboxWebhookVerifyChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreSandboxWebhookVerifyHmacSha256SigDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates SplitMarketplaceTx supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of splitMarketplaceTxPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateSplitMarketplaceTxChain(metrics);
    expect(passed.totalPolicies).toBe(splitMarketplaceTxPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = splitMarketplaceTxPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateSplitMarketplaceTxChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreSplitMarketplaceTxFarmerPoolShareDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates DamageCreditNote supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of damageCreditNotePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateDamageCreditNoteChain(metrics);
    expect(passed.totalPolicies).toBe(damageCreditNotePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = damageCreditNotePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateDamageCreditNoteChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreDamageCreditNoteSpoilagePhotoAiDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates SettlementZeroSum supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of settlementZeroSumPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateSettlementZeroSumChain(metrics);
    expect(passed.totalPolicies).toBe(settlementZeroSumPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = settlementZeroSumPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateSettlementZeroSumChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreSettlementZeroSumEscrowInVsOutDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
