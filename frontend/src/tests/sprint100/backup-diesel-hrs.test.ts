import { verifyBackupDieselHrs } from '../../modules/sprint100/backup-diesel-hrs';

describe('verifyBackupDieselHrs', () => {
  it('passes valid backup_diesel_hrs_val inside [48, 240] hours', () => {
    const res = verifyBackupDieselHrs({ subjectId: 'coldstorage-100-a', measured: 144.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 240 and invalid inputs', () => {
    expect(verifyBackupDieselHrs({ subjectId: 'coldstorage-100-b', measured: 288.0 }).passed).toBe(false);
    expect(() => verifyBackupDieselHrs({ subjectId: '', measured: 144.0 })).toThrow('subjectId');
    expect(() => verifyBackupDieselHrs({ subjectId: 'coldstorage-100-c', measured: -3 })).toThrow('backup_diesel_hrs_val');
  });
});
