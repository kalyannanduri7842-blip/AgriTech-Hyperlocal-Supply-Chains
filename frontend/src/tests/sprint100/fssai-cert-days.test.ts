import { verifyFssaiCertDays } from '../../modules/sprint100/fssai-cert-days';

describe('verifyFssaiCertDays', () => {
  it('passes valid fssai_cert_days_val inside [30, 1825] days_left', () => {
    const res = verifyFssaiCertDays({ subjectId: 'traceability-100-a', measured: 927.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 1825 and invalid inputs', () => {
    expect(verifyFssaiCertDays({ subjectId: 'traceability-100-b', measured: 2273.75 }).passed).toBe(false);
    expect(() => verifyFssaiCertDays({ subjectId: '', measured: 927.5 })).toThrow('subjectId');
    expect(() => verifyFssaiCertDays({ subjectId: 'traceability-100-c', measured: -3 })).toThrow('fssai_cert_days_val');
  });
});
