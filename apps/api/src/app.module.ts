import { Module } from "@nestjs/common";
import { ConfigModule } from "@nestjs/config";
import { AuthModule } from "./auth/auth.module";
import { DebtsModule } from "./debts/debts.module";
import { PaymentsModule } from "./payments/payments.module";
import { PrismaService } from "./prisma.service";
import { UsersModule } from "./users/users.module";

@Module({
  imports: [ConfigModule.forRoot({ isGlobal: true }), AuthModule, UsersModule, DebtsModule, PaymentsModule],
  providers: [PrismaService]
})
export class AppModule {}
