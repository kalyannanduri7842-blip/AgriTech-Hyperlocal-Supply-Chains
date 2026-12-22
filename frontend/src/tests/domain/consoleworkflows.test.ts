import { farmerParchiStatePolicyCatalog, evaluateFarmerParchiStateChain, scoreFarmerParchiStateOfflineDraftIdbDispatch } from '../../modules/consoleworkflows/farmer-parchi-state';
import { warehouseWaveBoardPolicyCatalog, evaluateWarehouseWaveBoardChain, scoreWarehouseWaveBoardFefoPickHighlightDispatch } from '../../modules/consoleworkflows/warehouse-wave-board';
import { marketplaceCartUiPolicyCatalog, evaluateMarketplaceCartUiChain, scoreMarketplaceCartUiMoqStepSpinnerDispatch } from '../../modules/consoleworkflows/marketplace-cart-ui';
import { traceQrTimelinePolicyCatalog, evaluateTraceQrTimelineChain, scoreTraceQrTimelineStepFarmToBinDispatch } from '../../modules/consoleworkflows/trace-qr-timeline';
import { fleetRouteMonitorPolicyCatalog, evaluateFleetRouteMonitorChain, scoreFleetRouteMonitorReeferGaugeLiveDispatch } from '../../modules/consoleworkflows/fleet-route-monitor';

describe('AgriConnect consoleworkflows supply modules', () => {
  it('evaluates FarmerParchiState supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of farmerParchiStatePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateFarmerParchiStateChain(metrics);
    expect(passed.totalPolicies).toBe(farmerParchiStatePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = farmerParchiStatePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateFarmerParchiStateChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreFarmerParchiStateOfflineDraftIdbDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates WarehouseWaveBoard supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of warehouseWaveBoardPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateWarehouseWaveBoardChain(metrics);
    expect(passed.totalPolicies).toBe(warehouseWaveBoardPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = warehouseWaveBoardPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateWarehouseWaveBoardChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreWarehouseWaveBoardFefoPickHighlightDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates MarketplaceCartUi supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of marketplaceCartUiPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateMarketplaceCartUiChain(metrics);
    expect(passed.totalPolicies).toBe(marketplaceCartUiPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = marketplaceCartUiPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateMarketplaceCartUiChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreMarketplaceCartUiMoqStepSpinnerDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates TraceQrTimeline supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of traceQrTimelinePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateTraceQrTimelineChain(metrics);
    expect(passed.totalPolicies).toBe(traceQrTimelinePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = traceQrTimelinePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateTraceQrTimelineChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreTraceQrTimelineStepFarmToBinDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates FleetRouteMonitor supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of fleetRouteMonitorPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateFleetRouteMonitorChain(metrics);
    expect(passed.totalPolicies).toBe(fleetRouteMonitorPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = fleetRouteMonitorPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateFleetRouteMonitorChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreFleetRouteMonitorReeferGaugeLiveDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
