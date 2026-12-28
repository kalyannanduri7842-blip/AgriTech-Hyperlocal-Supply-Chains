import { verifyColdPagerAckM } from '../../modules/sprint100/cold-pager-ack-m';

describe('verifyColdPagerAckM', () => {
  it('passes valid cold_pager_ack_m_val inside [1, 5] minutes', () => {
    const res = verifyColdPagerAckM({ subjectId: 'notifications-100-a', measured: 3.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 5 and invalid inputs', () => {
    expect(verifyColdPagerAckM({ subjectId: 'notifications-100-b', measured: 9.0 }).passed).toBe(false);
    expect(() => verifyColdPagerAckM({ subjectId: '', measured: 3.0 })).toThrow('subjectId');
    expect(() => verifyColdPagerAckM({ subjectId: 'notifications-100-c', measured: -3 })).toThrow('cold_pager_ack_m_val');
  });
});
