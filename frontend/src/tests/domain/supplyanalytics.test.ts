import { otifFillRateKpiPolicyCatalog, evaluateOtifFillRateKpiChain, scoreOtifFillRateKpiOnTimeInFull94Dispatch } from '../../modules/supplyanalytics/otif-fill-rate-kpi';
import { spoilageShrinkTreePolicyCatalog, evaluateSpoilageShrinkTreeChain, scoreSpoilageShrinkTreeFarmCullPctDispatch } from '../../modules/supplyanalytics/spoilage-shrink-tree';
import { unitEconomicsNetPolicyCatalog, evaluateUnitEconomicsNetChain, scoreUnitEconomicsNetGrossMarginKgDispatch } from '../../modules/supplyanalytics/unit-economics-net';
import { farmerRetentionCohortPolicyCatalog, evaluateFarmerRetentionCohortChain, scoreFarmerRetentionCohortSeasonKharifRabiDispatch } from '../../modules/supplyanalytics/farmer-retention-cohort';
import { executiveExportJobPolicyCatalog, evaluateExecutiveExportJobChain, scoreExecutiveExportJobCsvFormulaGuardDispatch } from '../../modules/supplyanalytics/executive-export-job';

describe('AgriConnect supplyanalytics supply modules', () => {
  it('evaluates OtifFillRateKpi supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of otifFillRateKpiPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateOtifFillRateKpiChain(metrics);
    expect(passed.totalPolicies).toBe(otifFillRateKpiPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = otifFillRateKpiPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateOtifFillRateKpiChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreOtifFillRateKpiOnTimeInFull94Dispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates SpoilageShrinkTree supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of spoilageShrinkTreePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateSpoilageShrinkTreeChain(metrics);
    expect(passed.totalPolicies).toBe(spoilageShrinkTreePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = spoilageShrinkTreePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateSpoilageShrinkTreeChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreSpoilageShrinkTreeFarmCullPctDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates UnitEconomicsNet supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of unitEconomicsNetPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateUnitEconomicsNetChain(metrics);
    expect(passed.totalPolicies).toBe(unitEconomicsNetPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = unitEconomicsNetPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateUnitEconomicsNetChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreUnitEconomicsNetGrossMarginKgDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates FarmerRetentionCohort supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of farmerRetentionCohortPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateFarmerRetentionCohortChain(metrics);
    expect(passed.totalPolicies).toBe(farmerRetentionCohortPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = farmerRetentionCohortPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateFarmerRetentionCohortChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreFarmerRetentionCohortSeasonKharifRabiDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ExecutiveExportJob supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of executiveExportJobPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateExecutiveExportJobChain(metrics);
    expect(passed.totalPolicies).toBe(executiveExportJobPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = executiveExportJobPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateExecutiveExportJobChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreExecutiveExportJobCsvFormulaGuardDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
