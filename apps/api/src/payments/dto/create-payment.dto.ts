import { IsDateString, IsNumber, IsString, Min } from "class-validator";

export class CreatePaymentDto {
  @IsString()
  debtId!: string;

  @IsString()
  userId!: string;

  @IsNumber()
  @Min(0.01)
  amount!: number;

  @IsDateString()
  paidAt!: string;
}
