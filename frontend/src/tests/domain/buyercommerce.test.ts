import { kiranaMorningCartPolicyCatalog, evaluateKiranaMorningCartChain, scoreKiranaMorningCartCutoff10pmSlotDispatch } from '../../modules/buyercommerce/kirana-morning-cart';
import { horecaChefSpecPolicyCatalog, evaluateHorecaChefSpecChain, scoreHorecaChefSpecPeeledCutYieldDispatch } from '../../modules/buyercommerce/horeca-chef-spec';
import { d2cHarvestBoxPolicyCatalog, evaluateD2cHarvestBoxChain, scoreD2cHarvestBoxSeasonalCropMixDispatch } from '../../modules/buyercommerce/d2c-harvest-box';
import { splitVendorRouterPolicyCatalog, evaluateSplitVendorRouterChain, scoreSplitVendorRouterClosestHubAssignDispatch } from '../../modules/buyercommerce/split-vendor-router';
import { couponHarvestPromoPolicyCatalog, evaluateCouponHarvestPromoChain, scoreCouponHarvestPromoFirstB2bOrderDispatch } from '../../modules/buyercommerce/coupon-harvest-promo';

describe('AgriConnect buyercommerce supply modules', () => {
  it('evaluates KiranaMorningCart supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of kiranaMorningCartPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateKiranaMorningCartChain(metrics);
    expect(passed.totalPolicies).toBe(kiranaMorningCartPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = kiranaMorningCartPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateKiranaMorningCartChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreKiranaMorningCartCutoff10pmSlotDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates HorecaChefSpec supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of horecaChefSpecPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateHorecaChefSpecChain(metrics);
    expect(passed.totalPolicies).toBe(horecaChefSpecPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = horecaChefSpecPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateHorecaChefSpecChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreHorecaChefSpecPeeledCutYieldDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates D2cHarvestBox supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of d2cHarvestBoxPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateD2cHarvestBoxChain(metrics);
    expect(passed.totalPolicies).toBe(d2cHarvestBoxPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = d2cHarvestBoxPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateD2cHarvestBoxChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreD2cHarvestBoxSeasonalCropMixDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates SplitVendorRouter supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of splitVendorRouterPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateSplitVendorRouterChain(metrics);
    expect(passed.totalPolicies).toBe(splitVendorRouterPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = splitVendorRouterPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateSplitVendorRouterChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreSplitVendorRouterClosestHubAssignDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates CouponHarvestPromo supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of couponHarvestPromoPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateCouponHarvestPromoChain(metrics);
    expect(passed.totalPolicies).toBe(couponHarvestPromoPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = couponHarvestPromoPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateCouponHarvestPromoChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreCouponHarvestPromoFirstB2bOrderDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
