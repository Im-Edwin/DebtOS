import { DebtStatus } from "@prisma/client";

export function resolveDebtStatus(principal: number, totalPaid: number, dueDate: Date): DebtStatus {
  const remaining = Math.max(principal - totalPaid, 0);
  if (remaining <= 0) return DebtStatus.PAID;
  if (dueDate.getTime() < Date.now()) return DebtStatus.OVERDUE;
  return DebtStatus.PENDING;
}
