import { ndviYieldEstimatorPolicyCatalog, evaluateNdviYieldEstimatorChain, scoreNdviYieldEstimatorSatelliteNdviAucDispatch } from '../../modules/harvestsupply/ndvi-yield-estimator';
import { harvestWindowEtaPolicyCatalog, evaluateHarvestWindowEtaChain, scoreHarvestWindowEtaFloweringToPickDispatch } from '../../modules/harvestsupply/harvest-window-eta';
import { darkstoreDemandSkuPolicyCatalog, evaluateDarkstoreDemandSkuChain, scoreDarkstoreDemandSkuHolyDaySpike2xDispatch } from '../../modules/harvestsupply/darkstore-demand-sku';
import { surplusGlutRouterPolicyCatalog, evaluateSurplusGlutRouterChain, scoreSurplusGlutRouterProcessingPulpDivDispatch } from '../../modules/harvestsupply/surplus-glut-router';
import { contractQuotaSplitPolicyCatalog, evaluateContractQuotaSplitChain, scoreContractQuotaSplitPlotYieldCommitDispatch } from '../../modules/harvestsupply/contract-quota-split';

describe('AgriConnect harvestsupply supply modules', () => {
  it('evaluates NdviYieldEstimator supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of ndviYieldEstimatorPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateNdviYieldEstimatorChain(metrics);
    expect(passed.totalPolicies).toBe(ndviYieldEstimatorPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = ndviYieldEstimatorPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateNdviYieldEstimatorChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreNdviYieldEstimatorSatelliteNdviAucDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates HarvestWindowEta supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of harvestWindowEtaPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateHarvestWindowEtaChain(metrics);
    expect(passed.totalPolicies).toBe(harvestWindowEtaPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = harvestWindowEtaPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateHarvestWindowEtaChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreHarvestWindowEtaFloweringToPickDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates DarkstoreDemandSku supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of darkstoreDemandSkuPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateDarkstoreDemandSkuChain(metrics);
    expect(passed.totalPolicies).toBe(darkstoreDemandSkuPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = darkstoreDemandSkuPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateDarkstoreDemandSkuChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreDarkstoreDemandSkuHolyDaySpike2xDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates SurplusGlutRouter supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of surplusGlutRouterPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateSurplusGlutRouterChain(metrics);
    expect(passed.totalPolicies).toBe(surplusGlutRouterPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = surplusGlutRouterPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateSurplusGlutRouterChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreSurplusGlutRouterProcessingPulpDivDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ContractQuotaSplit supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of contractQuotaSplitPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateContractQuotaSplitChain(metrics);
    expect(passed.totalPolicies).toBe(contractQuotaSplitPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = contractQuotaSplitPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateContractQuotaSplitChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreContractQuotaSplitPlotYieldCommitDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
