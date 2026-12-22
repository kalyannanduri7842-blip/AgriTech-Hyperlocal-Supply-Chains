import { faqMoistureDockagePolicyCatalog, evaluateFaqMoistureDockageChain, scoreFaqMoistureDockageGrainDickyProbeDispatch } from '../../modules/producegrading/faq-moisture-dockage';
import { hortiBrixSortingPolicyCatalog, evaluateHortiBrixSortingChain, scoreHortiBrixSortingOpticalBrixGradeDispatch } from '../../modules/producegrading/horti-brix-sorting';
import { mrlResidueScreenPolicyCatalog, evaluateMrlResidueScreenChain, scoreMrlResidueScreenEuCodexMrlCapDispatch } from '../../modules/producegrading/mrl-residue-screen';
import { aflatoxinMycotoxinPolicyCatalog, evaluateAflatoxinMycotoxinChain, scoreAflatoxinMycotoxinPpbElisaLimitDispatch } from '../../modules/producegrading/aflatoxin-mycotoxin';
import { milkFatSnfLactoPolicyCatalog, evaluateMilkFatSnfLactoChain, scoreMilkFatSnfLactoGerberFatPctDispatch } from '../../modules/producegrading/milk-fat-snf-lacto';

describe('AgriConnect producegrading supply modules', () => {
  it('evaluates FaqMoistureDockage supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of faqMoistureDockagePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateFaqMoistureDockageChain(metrics);
    expect(passed.totalPolicies).toBe(faqMoistureDockagePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = faqMoistureDockagePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateFaqMoistureDockageChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreFaqMoistureDockageGrainDickyProbeDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates HortiBrixSorting supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of hortiBrixSortingPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateHortiBrixSortingChain(metrics);
    expect(passed.totalPolicies).toBe(hortiBrixSortingPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = hortiBrixSortingPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateHortiBrixSortingChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreHortiBrixSortingOpticalBrixGradeDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates MrlResidueScreen supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of mrlResidueScreenPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateMrlResidueScreenChain(metrics);
    expect(passed.totalPolicies).toBe(mrlResidueScreenPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = mrlResidueScreenPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateMrlResidueScreenChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreMrlResidueScreenEuCodexMrlCapDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates AflatoxinMycotoxin supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of aflatoxinMycotoxinPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateAflatoxinMycotoxinChain(metrics);
    expect(passed.totalPolicies).toBe(aflatoxinMycotoxinPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = aflatoxinMycotoxinPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateAflatoxinMycotoxinChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreAflatoxinMycotoxinPpbElisaLimitDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates MilkFatSnfLacto supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of milkFatSnfLactoPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateMilkFatSnfLactoChain(metrics);
    expect(passed.totalPolicies).toBe(milkFatSnfLactoPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = milkFatSnfLactoPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateMilkFatSnfLactoChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreMilkFatSnfLactoGerberFatPctDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
