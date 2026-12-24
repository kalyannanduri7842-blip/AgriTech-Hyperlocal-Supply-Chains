import { checkAquaDissolvedO2 } from '../../modules/sprint26/aqua-dissolved-o2';

describe('checkAquaDissolvedO2', () => {
  it('passes valid aqua_dissolved_o2_val readings within [4.5, 12] mg_per_l', () => {
    const res = checkAquaDissolvedO2({ targetId: 'iot-26-a', reading: 8.25 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 12 and validates bounds', () => {
    expect(checkAquaDissolvedO2({ targetId: 'iot-26-b', reading: 16.0 }).passed).toBe(false);
    expect(() => checkAquaDissolvedO2({ targetId: '', reading: 8.25 })).toThrow('targetId');
    expect(() => checkAquaDissolvedO2({ targetId: 'iot-26-c', reading: -2 })).toThrow('aqua_dissolved_o2_val');
  });
});
