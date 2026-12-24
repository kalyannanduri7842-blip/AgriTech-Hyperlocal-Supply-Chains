import { checkSprayLogGeotag } from '../../modules/sprint26/spray-log-geotag';

describe('checkSprayLogGeotag', () => {
  it('passes valid spray_log_geotag_val readings within [1, 25] meters', () => {
    const res = checkSprayLogGeotag({ targetId: 'traceability-26-a', reading: 13.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 25 and validates bounds', () => {
    expect(checkSprayLogGeotag({ targetId: 'traceability-26-b', reading: 31.0 }).passed).toBe(false);
    expect(() => checkSprayLogGeotag({ targetId: '', reading: 13.0 })).toThrow('targetId');
    expect(() => checkSprayLogGeotag({ targetId: 'traceability-26-c', reading: -2 })).toThrow('spray_log_geotag_val');
  });
});
