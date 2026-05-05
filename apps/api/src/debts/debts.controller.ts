import { Body, Controller, Get, Post, Req, UseGuards } from "@nestjs/common";
import { ApiBearerAuth, ApiTags } from "@nestjs/swagger";
import { JwtAuthGuard } from "../auth/jwt-auth.guard";
import { Roles } from "../common/roles.decorator";
import { RolesGuard } from "../common/roles.guard";
import { AppRole } from "../common/roles.enum";
import { CreateDebtDto } from "./dto/create-debt.dto";
import { DebtsService } from "./debts.service";

type JwtUser = { userId: string; email: string; role: string };

@ApiTags("debts")
@ApiBearerAuth()
@UseGuards(JwtAuthGuard, RolesGuard)
@Controller("debts")
export class DebtsController {
  constructor(private readonly debtsService: DebtsService) {}

  @Get()
  findAll(@Req() req: { user: JwtUser }) {
    const u = req.user;
    return this.debtsService.list({ userId: u.userId, role: u.role });
  }

  @Roles(AppRole.ADMIN)
  @Post()
  create(@Body() dto: CreateDebtDto) {
    return this.debtsService.create(dto);
  }
}
