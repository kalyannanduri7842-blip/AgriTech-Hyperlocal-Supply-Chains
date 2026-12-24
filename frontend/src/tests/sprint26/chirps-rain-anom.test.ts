import { checkChirpsRainAnom } from '../../modules/sprint26/chirps-rain-anom';

describe('checkChirpsRainAnom', () => {
  it('passes valid chirps_rain_anom_val readings within [0, 25] pct_dev', () => {
    const res = checkChirpsRainAnom({ targetId: 'forecasting-26-a', reading: 12.5 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 25 and validates bounds', () => {
    expect(checkChirpsRainAnom({ targetId: 'forecasting-26-b', reading: 31.25 }).passed).toBe(false);
    expect(() => checkChirpsRainAnom({ targetId: '', reading: 12.5 })).toThrow('targetId');
    expect(() => checkChirpsRainAnom({ targetId: 'forecasting-26-c', reading: -2 })).toThrow('chirps_rain_anom_val');
  });
});
