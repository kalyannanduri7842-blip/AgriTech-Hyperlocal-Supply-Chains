import { evaluateEveningMarkdownCap } from '../../modules/sprint25/evening-markdown-cap';

describe('evaluateEveningMarkdownCap', () => {
  it('approves nominal evening_markdown_cap_score values inside [5, 45] pct_off', () => {
    const ok = evaluateEveningMarkdownCap({ entityKey: 'pricing-101', observedMetric: 25.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 45 and rejects negative inputs', () => {
    const over = evaluateEveningMarkdownCap({ entityKey: 'pricing-102', observedMetric: 55.0 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateEveningMarkdownCap({ entityKey: '', observedMetric: 25.0 })).toThrow('entityKey');
    expect(() => evaluateEveningMarkdownCap({ entityKey: 'pricing-103', observedMetric: -1 })).toThrow('evening_markdown_cap_score');
  });
});
