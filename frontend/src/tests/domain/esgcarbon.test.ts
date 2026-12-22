import { foodMileCo2CalcPolicyCatalog, evaluateFoodMileCo2CalcChain, scoreFoodMileCo2CalcKmTonDieselEfDispatch } from '../../modules/esgcarbon/food-mile-co2-calc';
import { soilSocCarbonMrvPolicyCatalog, evaluateSoilSocCarbonMrvChain, scoreSoilSocCarbonMrvNoTill085tHaDispatch } from '../../modules/esgcarbon/soil-soc-carbon-mrv';
import { zeroBurnStubblePolicyCatalog, evaluateZeroBurnStubbleChain, scoreZeroBurnStubbleHappySeederAcreDispatch } from '../../modules/esgcarbon/zero-burn-stubble';
import { waterFootprintDropPolicyCatalog, evaluateWaterFootprintDropChain, scoreWaterFootprintDropDripVsFloodSaveDispatch } from '../../modules/esgcarbon/water-footprint-drop';
import { plasticCrateSavingsPolicyCatalog, evaluatePlasticCrateSavingsChain, scorePlasticCrateSavingsSingleUseAvoidedDispatch } from '../../modules/esgcarbon/plastic-crate-savings';

describe('AgriConnect esgcarbon supply modules', () => {
  it('evaluates FoodMileCo2Calc supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of foodMileCo2CalcPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateFoodMileCo2CalcChain(metrics);
    expect(passed.totalPolicies).toBe(foodMileCo2CalcPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = foodMileCo2CalcPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateFoodMileCo2CalcChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreFoodMileCo2CalcKmTonDieselEfDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates SoilSocCarbonMrv supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of soilSocCarbonMrvPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateSoilSocCarbonMrvChain(metrics);
    expect(passed.totalPolicies).toBe(soilSocCarbonMrvPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = soilSocCarbonMrvPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateSoilSocCarbonMrvChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreSoilSocCarbonMrvNoTill085tHaDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ZeroBurnStubble supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of zeroBurnStubblePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateZeroBurnStubbleChain(metrics);
    expect(passed.totalPolicies).toBe(zeroBurnStubblePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = zeroBurnStubblePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateZeroBurnStubbleChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreZeroBurnStubbleHappySeederAcreDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates WaterFootprintDrop supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of waterFootprintDropPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateWaterFootprintDropChain(metrics);
    expect(passed.totalPolicies).toBe(waterFootprintDropPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = waterFootprintDropPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateWaterFootprintDropChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreWaterFootprintDropDripVsFloodSaveDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates PlasticCrateSavings supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of plasticCrateSavingsPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluatePlasticCrateSavingsChain(metrics);
    expect(passed.totalPolicies).toBe(plasticCrateSavingsPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = plasticCrateSavingsPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluatePlasticCrateSavingsChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scorePlasticCrateSavingsSingleUseAvoidedDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
