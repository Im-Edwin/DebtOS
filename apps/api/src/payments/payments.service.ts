import { Injectable } from "@nestjs/common";
import { PrismaService } from "../prisma.service";
import { resolveDebtStatus } from "../common/debt-status.util";
import { CreatePaymentDto } from "./dto/create-payment.dto";

@Injectable()
export class PaymentsService {
  constructor(private readonly prisma: PrismaService) {}

  async create(dto: CreatePaymentDto) {
    const payment = await this.prisma.payment.create({
      data: {
        debtId: dto.debtId,
        userId: dto.userId,
        amount: dto.amount,
        paidAt: new Date(dto.paidAt)
      }
    });

    const debt = await this.prisma.debt.findUnique({
      where: { id: dto.debtId },
      include: { payments: true }
    });
    if (debt) {
      const totalPaid = debt.payments.reduce((sum, p) => sum + p.amount, 0);
      const nextStatus = resolveDebtStatus(debt.principal, totalPaid, debt.dueDate);
      await this.prisma.debt.update({
        where: { id: debt.id },
        data: { status: nextStatus }
      });
    }

    return payment;
  }
}
