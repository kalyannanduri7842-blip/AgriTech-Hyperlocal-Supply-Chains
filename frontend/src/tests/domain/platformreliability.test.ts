import { pessimisticStockTxPolicyCatalog, evaluatePessimisticStockTxChain, scorePessimisticStockTxSelectForUpdateDispatch } from '../../modules/platformreliability/pessimistic-stock-tx';
import { flywaySchemaAuditPolicyCatalog, evaluateFlywaySchemaAuditChain, scoreFlywaySchemaAuditFkIndexEnforceDispatch } from '../../modules/platformreliability/flyway-schema-audit';
import { hikariMysqlTunerPolicyCatalog, evaluateHikariMysqlTunerChain, scoreHikariMysqlTunerMaxPoolSize30Dispatch } from '../../modules/platformreliability/hikari-mysql-tuner';
import { k8sReadinessProbePolicyCatalog, evaluateK8sReadinessProbeChain, scoreK8sReadinessProbeDbSelect1OkDispatch } from '../../modules/platformreliability/k8s-readiness-probe';
import { sloBurnBudgetPolicyCatalog, evaluateSloBurnBudgetChain, scoreSloBurnBudgetTarget999ApiDispatch } from '../../modules/platformreliability/slo-burn-budget';

describe('AgriConnect platformreliability supply modules', () => {
  it('evaluates PessimisticStockTx supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of pessimisticStockTxPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluatePessimisticStockTxChain(metrics);
    expect(passed.totalPolicies).toBe(pessimisticStockTxPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = pessimisticStockTxPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluatePessimisticStockTxChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scorePessimisticStockTxSelectForUpdateDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates FlywaySchemaAudit supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of flywaySchemaAuditPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateFlywaySchemaAuditChain(metrics);
    expect(passed.totalPolicies).toBe(flywaySchemaAuditPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = flywaySchemaAuditPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateFlywaySchemaAuditChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreFlywaySchemaAuditFkIndexEnforceDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates HikariMysqlTuner supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of hikariMysqlTunerPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateHikariMysqlTunerChain(metrics);
    expect(passed.totalPolicies).toBe(hikariMysqlTunerPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = hikariMysqlTunerPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateHikariMysqlTunerChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreHikariMysqlTunerMaxPoolSize30Dispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates K8sReadinessProbe supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of k8sReadinessProbePolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateK8sReadinessProbeChain(metrics);
    expect(passed.totalPolicies).toBe(k8sReadinessProbePolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = k8sReadinessProbePolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateK8sReadinessProbeChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreK8sReadinessProbeDbSelect1OkDispatch(96, 100, 1)).toBeLessThan(96);
  });

  it('evaluates SloBurnBudget supply chain policies and catches excursion failures', () => {
    const metrics: Record<string, number> = {};
    for (const policy of sloBurnBudgetPolicyCatalog) {
      metrics[policy.policyId] = 98;
    }
    const passed = evaluateSloBurnBudgetChain(metrics);
    expect(passed.totalPolicies).toBe(sloBurnBudgetPolicyCatalog.length);
    expect(passed.shipmentApproved).toBe(true);
    expect(passed.failedPolicies.length).toBe(0);

    const firstId = sloBurnBudgetPolicyCatalog[0].policyId;
    metrics[firstId] = 40;
    const failed = evaluateSloBurnBudgetChain(metrics);
    expect(failed.shipmentApproved).toBe(false);
    expect(failed.failedPolicies.map((p) => p.policyId)).toContain(firstId);
    expect(scoreSloBurnBudgetTarget999ApiDispatch(96, 100, 1)).toBeLessThan(96);
  });
});
