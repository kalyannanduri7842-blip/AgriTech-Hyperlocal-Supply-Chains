import { evaluateHikariPoolWait } from '../../modules/sprint25/hikari-pool-wait';

describe('evaluateHikariPoolWait', () => {
  it('approves nominal hikari_pool_wait_score values inside [1, 120] ms', () => {
    const ok = evaluateHikariPoolWait({ entityKey: 'devops-101', observedMetric: 60.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 120 and rejects negative inputs', () => {
    const over = evaluateHikariPoolWait({ entityKey: 'devops-102', observedMetric: 149.75 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateHikariPoolWait({ entityKey: '', observedMetric: 60.5 })).toThrow('entityKey');
    expect(() => evaluateHikariPoolWait({ entityKey: 'devops-103', observedMetric: -1 })).toThrow('hikari_pool_wait_score');
  });
});
