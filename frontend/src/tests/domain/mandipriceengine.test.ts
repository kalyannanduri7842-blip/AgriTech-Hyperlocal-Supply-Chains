import { mspParityBenchPolicyCatalog, evaluateMspParityBenchChain, scoreMspParityBenchFairAvgMspFloorDispatch } from '../../modules/mandipriceengine/msp-parity-bench';
import { shelfLifeMarkdownPolicyCatalog, evaluateShelfLifeMarkdownChain, scoreShelfLifeMarkdownLeafyGreenTtl18hDispatch } from '../../modules/mandipriceengine/shelf-life-markdown';
import { apmcPriceOraclePolicyCatalog, evaluateApmcPriceOracleChain, scoreApmcPriceOracleModalPriceMedianDispatch } from '../../modules/mandipriceengine/apmc-price-oracle';
import { bulkB2bTierSlabPolicyCatalog, evaluateBulkB2bTierSlabChain, scoreBulkB2bTierSlabHorecaCrateTierDispatch } from '../../modules/mandipriceengine/bulk-b2b-tier-slab';
import { auctionDutchTickPolicyCatalog, evaluateAuctionDutchTickChain, scoreAuctionDutchTickReservePriceMinDispatch } from '../../modules/mandipriceengine/auction-dutch-tick';

describe('AgriConnect mandipriceengine supply modules', () => {
  it('evaluates MspParityBench supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of mspParityBenchPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateMspParityBenchChain(metrics);
    expect(passed.totalPolicies).toBe(mspParityBenchPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = mspParityBenchPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateMspParityBenchChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreMspParityBenchFairAvgMspFloorDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ShelfLifeMarkdown supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of shelfLifeMarkdownPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateShelfLifeMarkdownChain(metrics);
    expect(passed.totalPolicies).toBe(shelfLifeMarkdownPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = shelfLifeMarkdownPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateShelfLifeMarkdownChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreShelfLifeMarkdownLeafyGreenTtl18hDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ApmcPriceOracle supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of apmcPriceOraclePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateApmcPriceOracleChain(metrics);
    expect(passed.totalPolicies).toBe(apmcPriceOraclePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = apmcPriceOraclePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateApmcPriceOracleChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreApmcPriceOracleModalPriceMedianDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates BulkB2bTierSlab supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of bulkB2bTierSlabPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateBulkB2bTierSlabChain(metrics);
    expect(passed.totalPolicies).toBe(bulkB2bTierSlabPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = bulkB2bTierSlabPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateBulkB2bTierSlabChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreBulkB2bTierSlabHorecaCrateTierDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates AuctionDutchTick supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of auctionDutchTickPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateAuctionDutchTickChain(metrics);
    expect(passed.totalPolicies).toBe(auctionDutchTickPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = auctionDutchTickPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateAuctionDutchTickChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreAuctionDutchTickReservePriceMinDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
