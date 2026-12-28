import { verifyApiIotHmacChk } from '../../modules/sprint100/api-iot-hmac-chk';

describe('verifyApiIotHmacChk', () => {
  it('passes valid api_iot_hmac_chk_val inside [100, 100] pct', () => {
    const res = verifyApiIotHmacChk({ subjectId: 'security-100-a', measured: 100.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 100 and invalid inputs', () => {
    expect(verifyApiIotHmacChk({ subjectId: 'security-100-b', measured: 104.0 }).passed).toBe(false);
    expect(() => verifyApiIotHmacChk({ subjectId: '', measured: 100.0 })).toThrow('subjectId');
    expect(() => verifyApiIotHmacChk({ subjectId: 'security-100-c', measured: -3 })).toThrow('api_iot_hmac_chk_val');
  });
});
