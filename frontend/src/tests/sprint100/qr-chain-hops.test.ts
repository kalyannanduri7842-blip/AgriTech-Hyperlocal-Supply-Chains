import { verifyQrChainHops } from '../../modules/sprint100/qr-chain-hops';

describe('verifyQrChainHops', () => {
  it('passes valid qr_chain_hops_val inside [3, 6] hops', () => {
    const res = verifyQrChainHops({ subjectId: 'traceability-100-a', measured: 4.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 6 and invalid inputs', () => {
    expect(verifyQrChainHops({ subjectId: 'traceability-100-b', measured: 10.0 }).passed).toBe(false);
    expect(() => verifyQrChainHops({ subjectId: '', measured: 4.5 })).toThrow('subjectId');
    expect(() => verifyQrChainHops({ subjectId: 'traceability-100-c', measured: -3 })).toThrow('qr_chain_hops_val');
  });
});
