import { kisanKycVerifierPolicyCatalog, evaluateKisanKycVerifierChain, scoreKisanKycVerifierAadhaarEkycTokenDispatch } from '../../modules/producerregistry/kisan-kyc-verifier';
import { landParcelPolygonPolicyCatalog, evaluateLandParcelPolygonChain, scoreLandParcelPolygonSurveyGeoFencingDispatch } from '../../modules/producerregistry/land-parcel-polygon';
import { fpoGovernanceScorePolicyCatalog, evaluateFpoGovernanceScoreChain, scoreFpoGovernanceScoreActiveMemberRatioDispatch } from '../../modules/producerregistry/fpo-governance-score';
import { inputCreditLimitPolicyCatalog, evaluateInputCreditLimitChain, scoreInputCreditLimitCropCycleLimitDispatch } from '../../modules/producerregistry/input-credit-limit';
import { advisoryLocalePushPolicyCatalog, evaluateAdvisoryLocalePushChain, scoreAdvisoryLocalePushIvrVernacularSmsDispatch } from '../../modules/producerregistry/advisory-locale-push';

describe('AgriConnect producerregistry supply modules', () => {
  it('evaluates KisanKycVerifier supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of kisanKycVerifierPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateKisanKycVerifierChain(metrics);
    expect(passed.totalPolicies).toBe(kisanKycVerifierPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = kisanKycVerifierPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateKisanKycVerifierChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreKisanKycVerifierAadhaarEkycTokenDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates LandParcelPolygon supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of landParcelPolygonPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateLandParcelPolygonChain(metrics);
    expect(passed.totalPolicies).toBe(landParcelPolygonPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = landParcelPolygonPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateLandParcelPolygonChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreLandParcelPolygonSurveyGeoFencingDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates FpoGovernanceScore supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of fpoGovernanceScorePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateFpoGovernanceScoreChain(metrics);
    expect(passed.totalPolicies).toBe(fpoGovernanceScorePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = fpoGovernanceScorePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateFpoGovernanceScoreChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreFpoGovernanceScoreActiveMemberRatioDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates InputCreditLimit supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of inputCreditLimitPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateInputCreditLimitChain(metrics);
    expect(passed.totalPolicies).toBe(inputCreditLimitPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = inputCreditLimitPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateInputCreditLimitChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreInputCreditLimitCropCycleLimitDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates AdvisoryLocalePush supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of advisoryLocalePushPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateAdvisoryLocalePushChain(metrics);
    expect(passed.totalPolicies).toBe(advisoryLocalePushPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = advisoryLocalePushPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateAdvisoryLocalePushChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreAdvisoryLocalePushIvrVernacularSmsDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
