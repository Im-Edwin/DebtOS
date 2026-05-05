"use client";

const API_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:4000";

export type LoginResponse = {
  accessToken: string;
  user: { id: string; fullName: string; email: string; role: string };
};

export async function apiLogin(email: string, password: string): Promise<LoginResponse> {
  const res = await fetch(`${API_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, password })
  });
  if (!res.ok) throw new Error("Login invalido");
  return res.json();
}

export async function apiGetDebts(token: string) {
  const res = await fetch(`${API_URL}/debts`, {
    headers: { Authorization: `Bearer ${token}` },
    cache: "no-store"
  });
  if (!res.ok) throw new Error("No se pudo cargar deudas");
  return res.json();
}

export async function apiGetUsers(token: string) {
  const res = await fetch(`${API_URL}/users`, {
    headers: { Authorization: `Bearer ${token}` },
    cache: "no-store"
  });
  if (!res.ok) throw new Error("No se pudo cargar usuarios");
  return res.json();
}

export async function apiCreateDebt(token: string, payload: Record<string, unknown>) {
  const res = await fetch(`${API_URL}/debts`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`
    },
    body: JSON.stringify(payload)
  });
  if (!res.ok) throw new Error("No se pudo crear deuda");
  return res.json();
}

export async function apiCreatePayment(token: string, payload: Record<string, unknown>) {
  const res = await fetch(`${API_URL}/payments`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`
    },
    body: JSON.stringify(payload)
  });
  if (!res.ok) throw new Error("No se pudo registrar pago");
  return res.json();
}

export async function apiCreateUser(token: string, payload: Record<string, unknown>) {
  const res = await fetch(`${API_URL}/users`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`
    },
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    const detail = await res.text();
    throw new Error(detail || "No se pudo crear el usuario");
  }
  return res.json();
}
