import { verifyFlywayMigMs } from '../../modules/sprint100/flyway-mig-ms';

describe('verifyFlywayMigMs', () => {
  it('passes valid flyway_mig_ms_val inside [20, 2500] ms', () => {
    const res = verifyFlywayMigMs({ subjectId: 'devops-100-a', measured: 1260.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 2500 and invalid inputs', () => {
    expect(verifyFlywayMigMs({ subjectId: 'devops-100-b', measured: 3120.0 }).passed).toBe(false);
    expect(() => verifyFlywayMigMs({ subjectId: '', measured: 1260.0 })).toThrow('subjectId');
    expect(() => verifyFlywayMigMs({ subjectId: 'devops-100-c', measured: -3 })).toThrow('flyway_mig_ms_val');
  });
});
