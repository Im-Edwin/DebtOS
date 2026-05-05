import { PrismaClient, Role } from "@prisma/client";
import * as bcrypt from "bcryptjs";

const prisma = new PrismaClient();

async function ensureUser(fullName: string, email: string, password: string, role: Role) {
  const exists = await prisma.user.findUnique({ where: { email } });
  if (exists) return exists;
  const passwordHash = await bcrypt.hash(password, 10);
  return prisma.user.create({
    data: {
      fullName,
      email,
      passwordHash,
      role
    }
  });
}

async function main() {
  await ensureUser("Administrador", "admin@debtos.local", "Admin123!", Role.ADMIN);
  await ensureUser("Mariana Familia", "mariana@debtos.local", "Mariana123!", Role.MEMBER);
}

main()
  .catch((err) => {
    console.error(err);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
