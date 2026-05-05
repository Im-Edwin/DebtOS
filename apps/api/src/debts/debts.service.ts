import { Injectable } from "@nestjs/common";
import { DebtStatus, Role } from "@prisma/client";
import { resolveDebtStatus } from "../common/debt-status.util";
import { PrismaService } from "../prisma.service";
import { CreateDebtDto } from "./dto/create-debt.dto";

type Actor = { userId: string; role: string };

@Injectable()
export class DebtsService {
  constructor(private readonly prisma: PrismaService) {}

  async list(actor: Actor) {
    const where =
      actor.role === Role.ADMIN ? {} : { userId: actor.userId };

    const debts = await this.prisma.debt.findMany({
      where,
      include: { user: true, payments: true },
      orderBy: { dueDate: "asc" }
    });

    const enriched = [];
    for (const debt of debts) {
      const paid = debt.payments.reduce((sum, p) => sum + p.amount, 0);
      const remaining = Math.max(debt.principal - paid, 0);
      const computed = resolveDebtStatus(debt.principal, paid, debt.dueDate);
      if (computed !== debt.status) {
        await this.prisma.debt.update({
          where: { id: debt.id },
          data: { status: computed }
        });
      }
      enriched.push({ ...debt, status: computed, paid, remaining });
    }
    return enriched;
  }

  async create(dto: CreateDebtDto) {
    const dueDate = new Date(dto.dueDate);
    const status = resolveDebtStatus(dto.principal, 0, dueDate);
    return this.prisma.debt.create({
      data: {
        title: dto.title,
        principal: dto.principal,
        dueDate,
        notes: dto.notes,
        userId: dto.userId,
        status
      }
    });
  }
}
