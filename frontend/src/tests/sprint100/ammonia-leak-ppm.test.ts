import { verifyAmmoniaLeakPpm } from '../../modules/sprint100/ammonia-leak-ppm';

describe('verifyAmmoniaLeakPpm', () => {
  it('passes valid ammonia_leak_ppm_val inside [0, 25] ppm', () => {
    const res = verifyAmmoniaLeakPpm({ subjectId: 'coldstorage-100-a', measured: 12.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 25 and invalid inputs', () => {
    expect(verifyAmmoniaLeakPpm({ subjectId: 'coldstorage-100-b', measured: 31.25 }).passed).toBe(false);
    expect(() => verifyAmmoniaLeakPpm({ subjectId: '', measured: 12.5 })).toThrow('subjectId');
    expect(() => verifyAmmoniaLeakPpm({ subjectId: 'coldstorage-100-c', measured: -3 })).toThrow('ammonia_leak_ppm_val');
  });
});
