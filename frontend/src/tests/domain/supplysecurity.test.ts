import { tenantChapterAclPolicyCatalog, evaluateTenantChapterAclChain, scoreTenantChapterAclFpoRowIsolationDispatch } from '../../modules/supplysecurity/tenant-chapter-acl';
import { qrTamperHmacLockPolicyCatalog, evaluateQrTamperHmacLockChain, scoreQrTamperHmacLockEpochHmacTagDispatch } from '../../modules/supplysecurity/qr-tamper-hmac-lock';
import { uploadPhotoSanPolicyCatalog, evaluateUploadPhotoSanChain, scoreUploadPhotoSanExifGpsVerifyDispatch } from '../../modules/supplysecurity/upload-photo-san';
import { apiBurstRatelimitPolicyCatalog, evaluateApiBurstRatelimitChain, scoreApiBurstRatelimitIotIngestBucketDispatch } from '../../modules/supplysecurity/api-burst-ratelimit';
import { auditImmutableLogPolicyCatalog, evaluateAuditImmutableLogChain, scoreAuditImmutableLogSha256PrevLinkDispatch } from '../../modules/supplysecurity/audit-immutable-log';

describe('AgriConnect supplysecurity supply modules', () => {
  it('evaluates TenantChapterAcl supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of tenantChapterAclPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateTenantChapterAclChain(metrics);
    expect(passed.totalPolicies).toBe(tenantChapterAclPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = tenantChapterAclPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateTenantChapterAclChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreTenantChapterAclFpoRowIsolationDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates QrTamperHmacLock supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of qrTamperHmacLockPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateQrTamperHmacLockChain(metrics);
    expect(passed.totalPolicies).toBe(qrTamperHmacLockPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = qrTamperHmacLockPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateQrTamperHmacLockChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreQrTamperHmacLockEpochHmacTagDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates UploadPhotoSan supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of uploadPhotoSanPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateUploadPhotoSanChain(metrics);
    expect(passed.totalPolicies).toBe(uploadPhotoSanPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = uploadPhotoSanPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateUploadPhotoSanChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreUploadPhotoSanExifGpsVerifyDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates ApiBurstRatelimit supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of apiBurstRatelimitPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateApiBurstRatelimitChain(metrics);
    expect(passed.totalPolicies).toBe(apiBurstRatelimitPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = apiBurstRatelimitPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateApiBurstRatelimitChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreApiBurstRatelimitIotIngestBucketDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates AuditImmutableLog supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of auditImmutableLogPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateAuditImmutableLogChain(metrics);
    expect(passed.totalPolicies).toBe(auditImmutableLogPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = auditImmutableLogPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateAuditImmutableLogChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreAuditImmutableLogSha256PrevLinkDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
