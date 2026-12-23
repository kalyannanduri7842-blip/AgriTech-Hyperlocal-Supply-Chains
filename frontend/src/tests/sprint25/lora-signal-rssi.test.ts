import { evaluateLoraSignalRssi } from '../../modules/sprint25/lora-signal-rssi';

describe('evaluateLoraSignalRssi', () => {
  it('approves nominal lora_signal_rssi_score values inside [40, 115] rssi_score', () => {
    const ok = evaluateLoraSignalRssi({ entityKey: 'iot-101', observedMetric: 77.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 115 and rejects negative inputs', () => {
    const over = evaluateLoraSignalRssi({ entityKey: 'iot-102', observedMetric: 133.75 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateLoraSignalRssi({ entityKey: '', observedMetric: 77.5 })).toThrow('entityKey');
    expect(() => evaluateLoraSignalRssi({ entityKey: 'iot-103', observedMetric: -1 })).toThrow('lora_signal_rssi_score');
  });
});
