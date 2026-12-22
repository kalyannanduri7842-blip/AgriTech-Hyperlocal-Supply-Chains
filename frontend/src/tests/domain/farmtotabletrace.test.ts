import { lotLineageMerklePolicyCatalog, evaluateLotLineageMerkleChain, scoreLotLineageMerkleSeedLotOriginDispatch } from '../../modules/farmtotabletrace/lot-lineage-merkle';
import { consumerQrResolverPolicyCatalog, evaluateConsumerQrResolverChain, scoreConsumerQrResolverScanSub100msHitDispatch } from '../../modules/farmtotabletrace/consumer-qr-resolver';
import { recallBlastTracerPolicyCatalog, evaluateRecallBlastTracerChain, scoreRecallBlastTracerOneUpOneDownDispatch } from '../../modules/farmtotabletrace/recall-blast-tracer';
import { fssaiHygieneLedgerPolicyCatalog, evaluateFssaiHygieneLedgerChain, scoreFssaiHygieneLedgerLicenseExpiryChkDispatch } from '../../modules/farmtotabletrace/fssai-hygiene-ledger';
import { splitMergeGenealogyPolicyCatalog, evaluateSplitMergeGenealogyChain, scoreSplitMergeGenealogyParentCrateBlendDispatch } from '../../modules/farmtotabletrace/split-merge-genealogy';

describe('AgriConnect farmtotabletrace supply modules', () => {
  it('evaluates LotLineageMerkle supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of lotLineageMerklePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateLotLineageMerkleChain(metrics);
    expect(passed.totalPolicies).toBe(lotLineageMerklePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = lotLineageMerklePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateLotLineageMerkleChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreLotLineageMerkleSeedLotOriginDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ConsumerQrResolver supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of consumerQrResolverPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateConsumerQrResolverChain(metrics);
    expect(passed.totalPolicies).toBe(consumerQrResolverPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = consumerQrResolverPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateConsumerQrResolverChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreConsumerQrResolverScanSub100msHitDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates RecallBlastTracer supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of recallBlastTracerPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateRecallBlastTracerChain(metrics);
    expect(passed.totalPolicies).toBe(recallBlastTracerPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = recallBlastTracerPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateRecallBlastTracerChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreRecallBlastTracerOneUpOneDownDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates FssaiHygieneLedger supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of fssaiHygieneLedgerPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateFssaiHygieneLedgerChain(metrics);
    expect(passed.totalPolicies).toBe(fssaiHygieneLedgerPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = fssaiHygieneLedgerPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateFssaiHygieneLedgerChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreFssaiHygieneLedgerLicenseExpiryChkDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates SplitMergeGenealogy supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of splitMergeGenealogyPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateSplitMergeGenealogyChain(metrics);
    expect(passed.totalPolicies).toBe(splitMergeGenealogyPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = splitMergeGenealogyPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateSplitMergeGenealogyChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreSplitMergeGenealogyParentCrateBlendDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
