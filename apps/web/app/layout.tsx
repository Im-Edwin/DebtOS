import "./globals.css";
import type { Metadata } from "next";

export const metadata: Metadata = {
  title: "DebtOS Family PRO",
  description: "Gestion profesional de deudas familiares"
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="es">
      <body>{children}</body>
    </html>
  );
}
