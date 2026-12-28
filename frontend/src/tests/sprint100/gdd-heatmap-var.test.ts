import { verifyGddHeatmapVar } from '../../modules/sprint100/gdd-heatmap-var';

describe('verifyGddHeatmapVar', () => {
  it('passes valid gdd_heatmap_var_val inside [0, 4] days_err', () => {
    const res = verifyGddHeatmapVar({ subjectId: 'forecasting-100-a', measured: 2.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 4 and invalid inputs', () => {
    expect(verifyGddHeatmapVar({ subjectId: 'forecasting-100-b', measured: 8.0 }).passed).toBe(false);
    expect(() => verifyGddHeatmapVar({ subjectId: '', measured: 2.0 })).toThrow('subjectId');
    expect(() => verifyGddHeatmapVar({ subjectId: 'forecasting-100-c', measured: -3 })).toThrow('gdd_heatmap_var_val');
  });
});
