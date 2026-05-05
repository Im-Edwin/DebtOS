import { Module } from "@nestjs/common";
import { PrismaService } from "../prisma.service";
import { DebtsController } from "./debts.controller";
import { DebtsService } from "./debts.service";

@Module({
  controllers: [DebtsController],
  providers: [DebtsService, PrismaService]
})
export class DebtsModule {}
