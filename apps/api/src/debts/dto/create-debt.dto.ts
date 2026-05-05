import { IsDateString, IsNumber, IsOptional, IsString, Min } from "class-validator";

export class CreateDebtDto {
  @IsString()
  title!: string;

  @IsNumber()
  @Min(0.01)
  principal!: number;

  @IsDateString()
  dueDate!: string;

  @IsOptional()
  @IsString()
  notes?: string;

  @IsString()
  userId!: string;
}
