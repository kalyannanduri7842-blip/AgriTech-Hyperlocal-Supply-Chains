import { verifySmsDlrSuccess } from '../../modules/sprint100/sms-dlr-success';

describe('verifySmsDlrSuccess', () => {
  it('passes valid sms_dlr_success_val inside [96, 100] pct_dlr', () => {
    const res = verifySmsDlrSuccess({ subjectId: 'notifications-100-a', measured: 98.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 100 and invalid inputs', () => {
    expect(verifySmsDlrSuccess({ subjectId: 'notifications-100-b', measured: 104.0 }).passed).toBe(false);
    expect(() => verifySmsDlrSuccess({ subjectId: '', measured: 98.0 })).toThrow('subjectId');
    expect(() => verifySmsDlrSuccess({ subjectId: 'notifications-100-c', measured: -3 })).toThrow('sms_dlr_success_val');
  });
});
